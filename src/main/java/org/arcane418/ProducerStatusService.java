package org.arcane418;

public class ProducerStatusService {

    public Status getStatus() {
        return new Status.InternalError("test");
    }
}
