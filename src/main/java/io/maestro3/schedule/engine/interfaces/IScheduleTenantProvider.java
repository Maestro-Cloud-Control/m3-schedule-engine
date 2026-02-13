package io.maestro3.schedule.engine.interfaces;

import io.maestro3.schedule.engine.model.ScheduleEntity;

@FunctionalInterface
public interface IScheduleTenantProvider<TENANT> {

    TENANT getTenant(ScheduleEntity<?> schedule);
}
