package io.maestro3.schedule.engine.service.job.processor;

import io.maestro3.job.engine.IJobProcessor;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;

public interface IScheduleJobProcessor<DATA> extends IJobProcessor<DATA> {

    boolean isBatchScheduleData();

    IScheduleResourceType getResourceType();
}