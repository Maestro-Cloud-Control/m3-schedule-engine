package io.maestro3.schedule.engine.model.task;

import java.util.Date;

public class FixedTimeTaskDescriptor implements IScheduledTaskDescriptor {

    private final long executionTimeMillis;
    private final IScheduleAction action;

    public FixedTimeTaskDescriptor(long executionTimeMillis, IScheduleAction action) {
        this.executionTimeMillis = executionTimeMillis;
        this.action = action;
    }

    @Override
    public boolean isPeriodical() {
        return false;
    }

    @Override
    public ScheduleNextExecutionInfo getNextExecutionInfo(Date currentDate) {
        return new ScheduleNextExecutionInfo(executionTimeMillis, action);
    }

    @Override
    public String getCron() {
        return null;
    }
}
