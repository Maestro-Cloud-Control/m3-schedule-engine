package io.maestro3.schedule.engine.service;

import io.maestro3.schedule.engine.model.ScheduleEntity;

public interface IScheduleAnalyzer<SCHEDULE> {

    void processSchedules();

    void processCreateSchedule(ScheduleEntity<SCHEDULE> schedule);

    void processRemoveSchedule(ScheduleEntity<SCHEDULE> schedule);
}
