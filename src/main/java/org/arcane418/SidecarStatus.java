package org.arcane418;

public sealed interface SidecarStatus {
    sealed interface Working extends SidecarStatus {
        record BusWorking() implements Working {
        }

        record PlcRuntimeWorking() implements Working {
        }

        record VarError() implements Working {
        }
    }

    record Standby() implements SidecarStatus {
    }

    sealed interface InternalError extends SidecarStatus {
        record BusError(String error) implements InternalError {
        }

        record PlcRuntimeError(String error) implements InternalError {
        }

        record VarError(String error) implements InternalError {
        }
    }
}
