package io.maestro3.schedule.engine.interfaces;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;

import java.util.Collection;

public interface IScheduleResourceService<TENANT, REGION, RESOURCE extends IScheduleResource> {

    Collection<RESOURCE> getResources(TENANT tenant, REGION region, ScheduleEntity<?> schedule) throws Exception;

    Collection<RESOURCE> acceptResourcesForScheduleExecution(ScheduleEntity<?> schedule, Collection<RESOURCE> scheduleAffectedResources);

    IScheduleResourceType getResourceType();
}
