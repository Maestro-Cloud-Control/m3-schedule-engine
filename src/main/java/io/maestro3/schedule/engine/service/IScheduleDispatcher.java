package io.maestro3.schedule.engine.service;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;

public interface IScheduleDispatcher {

    <RESOURCE extends IScheduleResource> void execute(ScheduleResourceDto<RESOURCE> dto);
}
