package io.maestro3.schedule.engine.resource;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.ScheduleEntity;

public class ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE extends IScheduleResource> {

    private final TENANT tenant;
    private final REGION region;
    private final ScheduleEntity<SCHEDULE> schedule;
    private final IScheduleResources<RESOURCE> scheduleResources;
    private final String invalidScheduleMessage;

    public ScheduleResourcesInfo(TENANT tenant, REGION region, ScheduleEntity<SCHEDULE> schedule, IScheduleResources<RESOURCE> scheduleResources) {
        this.tenant = tenant;
        this.region = region;
        this.schedule = schedule;
        this.scheduleResources = scheduleResources;
        this.invalidScheduleMessage = null;
    }

    public ScheduleResourcesInfo(TENANT tenant, REGION region, ScheduleEntity<SCHEDULE> schedule, String invalidScheduleMessage) {
        this.tenant = tenant;
        this.region = region;
        this.schedule = schedule;
        this.scheduleResources = null;
        this.invalidScheduleMessage = invalidScheduleMessage;
    }

    public TENANT getTenant() {
        return tenant;
    }

    public REGION getRegion() {
        return region;
    }

    public ScheduleEntity<SCHEDULE> getSchedule() {
        return schedule;
    }

    public IScheduleResources<RESOURCE> getScheduleResources() {
        return scheduleResources;
    }

    public String getInvalidScheduleMessage() {
        return invalidScheduleMessage;
    }
}
