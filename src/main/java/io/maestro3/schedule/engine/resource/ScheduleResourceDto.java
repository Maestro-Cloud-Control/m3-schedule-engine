package io.maestro3.schedule.engine.resource;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.ScheduleEntity;

public class ScheduleResourceDto<RESOURCE extends IScheduleResource> {

    private final ScheduleEntity<?> schedule;
    private final RESOURCE resource;

    public ScheduleResourceDto(ScheduleEntity<?> schedule, RESOURCE resource) {
        this.schedule = schedule;
        this.resource = resource;
    }

    public ScheduleEntity<?> getSchedule() {
        return schedule;
    }

    public RESOURCE getResource() {
        return resource;
    }
}
