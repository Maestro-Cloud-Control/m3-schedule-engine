package io.maestro3.schedule.engine.exception;

public final class ScheduleManagementException extends RuntimeException {

    public ScheduleManagementException(String message) {
        super(message);
    }

    public ScheduleManagementException(String message, Throwable cause) {
        super(message, cause);
    }

    public ScheduleManagementException(Throwable cause) {
        super(cause);
    }
}
