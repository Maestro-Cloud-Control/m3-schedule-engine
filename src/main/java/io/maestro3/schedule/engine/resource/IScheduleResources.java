package io.maestro3.schedule.engine.resource;

import java.util.Collection;

public interface IScheduleResources<RESOURCE> {

    IScheduleResourceType getResourceType();

    Collection<RESOURCE> getResources();
}
