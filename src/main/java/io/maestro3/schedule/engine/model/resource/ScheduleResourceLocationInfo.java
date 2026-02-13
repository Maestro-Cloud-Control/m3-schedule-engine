package io.maestro3.schedule.engine.model.resource;

import java.util.Map;

public class ScheduleResourceLocationInfo {

    private final String resourceId;
    private final Map<String, String> resourceLocationInfoMap;

    public ScheduleResourceLocationInfo(String resourceId, Map<String, String> resourceLocationInfoMap) {
        this.resourceId = resourceId;
        this.resourceLocationInfoMap = resourceLocationInfoMap;
    }

    public String getResourceId() {
        return resourceId;
    }

    public Map<String, String> getResourceLocationInfoMap() {
        return resourceLocationInfoMap;
    }
}
