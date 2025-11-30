package org.arcane418;

import java.time.Duration;
import java.util.concurrent.locks.LockSupport;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        var scanner = new StatusService(new ProducerStatusService(), new ProducerStatusService());
        scanner.startUp();
        while (true) {
            LockSupport.parkNanos(Duration.ofSeconds(1).toNanos());
        }
    }
}
