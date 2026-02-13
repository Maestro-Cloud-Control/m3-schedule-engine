package io.maestro3.schedule.engine.resource;

import java.util.Collection;
import java.util.Collections;

public class ScheduleResources<RESOURCE> implements IScheduleResources<RESOURCE> {

    private final IScheduleResourceType resourceType;
    private final Collection<RESOURCE> resources;

    public ScheduleResources(IScheduleResourceType resourceType) {
        this.resourceType = resourceType;
        this.resources = Collections.emptyList();
    }

    public ScheduleResources(IScheduleResourceType resourceType, Collection<RESOURCE> resources) {
        this.resourceType = resourceType;
        this.resources = resources;
    }

    @Override
    public IScheduleResourceType getResourceType() {
        return resourceType;
    }

    @Override
    public Collection<RESOURCE> getResources() {
        return resources;
    }
}
