package org.arcane418;

public sealed interface Status {
    record Standby() implements Status {
    }


    record Running() implements Status {
    }


    record InternalError(String error) implements Status {
    }
}
