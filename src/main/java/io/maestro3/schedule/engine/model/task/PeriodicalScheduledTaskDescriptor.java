package io.maestro3.schedule.engine.model.task;

import io.maestro3.schedule.engine.exception.ScheduleManagementException;
import io.maestro3.schedule.engine.utils.ScheduleEngineUtils;

import java.util.Calendar;
import java.util.Date;

public class PeriodicalScheduledTaskDescriptor implements IScheduledTaskDescriptor {

    private final RegularScheduledTaskDescriptor firstDescriptor;
    private final RegularScheduledTaskDescriptor secondDescriptor;

    public PeriodicalScheduledTaskDescriptor(RegularScheduledTaskDescriptor firstDescriptor,
                                             RegularScheduledTaskDescriptor secondDescriptor) {
        this.firstDescriptor = firstDescriptor;
        this.secondDescriptor = secondDescriptor;
    }

    public RegularScheduledTaskDescriptor getFirstDescriptor() {
        return firstDescriptor;
    }

    public RegularScheduledTaskDescriptor getSecondDescriptor() {
        return secondDescriptor;
    }

    @Override
    public boolean isPeriodical() {
        return true;
    }

    @Override
    public ScheduleNextExecutionInfo getNextExecutionInfo(Date currentDate) {
        try {
            final Date firstTaskDate = ScheduleEngineUtils.getNextRunDate(firstDescriptor.getCron(), currentDate);
            final Date secondTaskDate = ScheduleEngineUtils.getNextRunDate(secondDescriptor.getCron(), currentDate);
            final Calendar calendar = Calendar.getInstance();
            calendar.setTime(currentDate);
            final int currentDay = calendar.get(Calendar.DAY_OF_MONTH);
            calendar.setTime(firstTaskDate);
            final int firstTaskDay = calendar.get(Calendar.DAY_OF_MONTH);
            calendar.setTime(secondTaskDate);
            final int secondTaskDay = calendar.get(Calendar.DAY_OF_MONTH);
            if (currentDay == firstTaskDay || currentDay == secondTaskDay) {
                if (currentDay == firstTaskDay) {
                    return new ScheduleNextExecutionInfo(firstTaskDate.getTime(), firstDescriptor.getAction());
                }
                return new ScheduleNextExecutionInfo(secondTaskDate.getTime(), secondDescriptor.getAction());
            }
            return new ScheduleNextExecutionInfo(firstTaskDate.getTime(), firstDescriptor.getAction());
        } catch (Exception ex) {
            throw new ScheduleManagementException("Failed to calculate next run date for schedule ", ex);
        }
    }

    @Override
    public String getCron() {
        return firstDescriptor.getCron();
    }
}
