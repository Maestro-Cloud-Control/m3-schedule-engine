package io.maestro3.schedule.engine.resource.processor;


import io.maestro3.schedule.engine.resource.IScheduleResourceType;

public interface IScheduleResourceProcessorFactory {
    IScheduleResourceActionProcessor<?> get(IScheduleResourceType resourceType);
}
