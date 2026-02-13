package io.maestro3.schedule.engine.interfaces;

import io.maestro3.schedule.engine.model.ScheduleEntity;

@FunctionalInterface
public interface IScheduleRegionProvider<TENANT, REGION> {

    REGION getRegion(ScheduleEntity<?> schedule, TENANT tenant);
}
