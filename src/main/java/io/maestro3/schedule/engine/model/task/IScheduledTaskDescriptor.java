package io.maestro3.schedule.engine.model.task;

import java.util.Date;

public interface IScheduledTaskDescriptor {

    boolean isPeriodical();

    ScheduleNextExecutionInfo getNextExecutionInfo(Date currentDate);

    String getCron();
}
