package io.maestro3.schedule.engine.resource.mapper;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.ScheduleResourcesInfo;

import java.util.Collection;

public interface IScheduleResourceMapper<TENANT, REGION> {

    <SCHEDULE, RESOURCE extends IScheduleResource> ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> getScheduleResources(ScheduleEntity<SCHEDULE> schedule);

    <SCHEDULE, RESOURCE extends IScheduleResource> Collection<ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE>> getScheduleResources(Collection<ScheduleEntity<SCHEDULE>> schedules);
}
