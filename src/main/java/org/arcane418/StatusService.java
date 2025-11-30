package org.arcane418;

import java.lang.invoke.MethodHandles;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor;

public class StatusService {

    private record Task(SidecarStatus status, String source, long time) {
        private Task {
        }

        public Task(SidecarStatus status, String source) {
            this(status, source, System.nanoTime());
        }
    }


    private volatile JobThread scanStatus;
    private final ProducerStatusService statusService;
    private final ProducerStatusService statusService2;

    private final BlockingQueue<Task> taskQueue = new LinkedBlockingQueue<>();

    public StatusService(ProducerStatusService statusService, ProducerStatusService statusService2) {
        this.statusService = statusService;
        this.statusService2 = statusService2;
    }

    public void startUp() {
        scanStatus = new JobThread(this::statusScan);
    }

    private void statusScan(AtomicBoolean isStop, CompletableFuture<VoidType> futureStop) {
        while (true) {
            if (isStop.get()) {
                futureStop.complete(VoidType.INSTANCE);
                return;
            }
            try {
                Thread.sleep(Duration.ofMillis(500));
            } catch (InterruptedException e) {
                isStop.set(true);
                futureStop.complete(VoidType.INSTANCE);
            }

            if (statusService.getStatus() instanceof Status.InternalError(String error)) {
                taskQueue.add(new Task(new SidecarStatus.InternalError.PlcRuntimeError(error), "BUS"));
                continue;
            }

            switch (statusService2.getStatus()) {
                case Status.InternalError internalError -> {
                    taskQueue.add(new Task(new SidecarStatus.InternalError.PlcRuntimeError(internalError.error()), "test"));
                    continue;
                }
                case Status.Running running -> {
                }
                case Status.Standby standby -> {
                    taskQueue.add(new Task(new SidecarStatus.Standby(), "test"));
                    continue;
                }
            }
        }
    }

}
