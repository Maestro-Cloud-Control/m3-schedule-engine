package io.maestro3.schedule.engine.resource.processor;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;

public interface IScheduleResourceActionProcessor<RESOURCE extends IScheduleResource> {

    void execute(ScheduleResourceDto<RESOURCE> dto);

    IScheduleResourceType getSupportedType();
}
