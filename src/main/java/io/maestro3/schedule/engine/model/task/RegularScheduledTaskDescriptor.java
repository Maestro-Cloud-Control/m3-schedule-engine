package io.maestro3.schedule.engine.model.task;

import io.maestro3.schedule.engine.utils.ScheduleEngineUtils;

import java.util.Date;

public class RegularScheduledTaskDescriptor implements IScheduledTaskDescriptor {

    private final String cron;
    private final IScheduleAction action;

    public RegularScheduledTaskDescriptor(String cron, IScheduleAction action) {
        this.cron = cron;
        this.action = action;
    }

    @Override
    public String getCron() {
        return cron;
    }

    public IScheduleAction getAction() {
        return action;
    }

    @Override
    public boolean isPeriodical() {
        return false;
    }

    @Override
    public ScheduleNextExecutionInfo getNextExecutionInfo(final Date currentDate) {
        final Date nextRunDate = ScheduleEngineUtils.getNextRunDate(cron, currentDate);
        return new ScheduleNextExecutionInfo(nextRunDate.getTime(), action);
    }
}
