package io.maestro3.schedule.engine.interfaces;

import io.maestro3.schedule.engine.model.ScheduleEntity;

import java.util.Collection;

public interface IDbScheduleManagementService<SCHEDULE> {

    void removeSchedule(String tenantName, String scheduleName);

    Collection<ScheduleEntity<?>> getSchedulesByTenantAndRegion(ScheduleEntity<?> schedule);

    Collection<ScheduleEntity<SCHEDULE>> getPossiblyOverriddenSchedules(ScheduleEntity<SCHEDULE> schedule);

    Collection<ScheduleEntity<SCHEDULE>> getPotentialSchedulesToOverride(Collection<ScheduleEntity<SCHEDULE>> schedulesToCreate);

    void setExecutionJobId(ScheduleEntity<SCHEDULE> schedule, String executionJobId);

    void removeExecutionJobId(ScheduleEntity<SCHEDULE> schedule);

    void removeEmptyMark(ScheduleEntity<SCHEDULE> schedule);

    void markAsEmpty(ScheduleEntity<SCHEDULE> schedule);

    void updateNextExecution(ScheduleEntity<SCHEDULE> schedule);
}
