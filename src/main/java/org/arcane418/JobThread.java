package org.arcane418;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public record JobThread(Thread jobThread, AtomicBoolean isStop, CompletableFuture<VoidType> futureStop) {

    @FunctionalInterface
    public interface Task {
        void runTask(AtomicBoolean isStop, CompletableFuture<VoidType> futureStop);
    }

    public JobThread(Task task) {
        var isStop = new AtomicBoolean();
        var futureStop = new CompletableFuture<VoidType>();
        var jobThread = Thread.ofVirtual().start(() -> task.runTask(isStop, futureStop));
        this(jobThread, isStop, futureStop);
    }

    public void stopThread() {
        isStop().set(true);
        jobThread().interrupt();
        futureStop().join();
    }
}
