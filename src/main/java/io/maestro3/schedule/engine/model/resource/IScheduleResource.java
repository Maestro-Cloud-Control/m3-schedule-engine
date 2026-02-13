package io.maestro3.schedule.engine.model.resource;

import java.util.Collection;

public interface IScheduleResource {

    String getTenantName();

    String getRegionName();

    String getResourceId();

    String getResourceOwner();

    Collection<ScheduleResourceTag> getResourceTags();
}
