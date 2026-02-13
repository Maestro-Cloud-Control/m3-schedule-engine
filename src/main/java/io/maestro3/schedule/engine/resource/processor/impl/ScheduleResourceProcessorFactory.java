package io.maestro3.schedule.engine.resource.processor.impl;

import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceProcessorFactory;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ScheduleResourceProcessorFactory implements IScheduleResourceProcessorFactory {

    private final Map<String, IScheduleResourceActionProcessor<?>> processorMap;

    public ScheduleResourceProcessorFactory(Collection<IScheduleResourceActionProcessor<?>> processors) {
        this.processorMap = processors.stream()
                .collect(Collectors.toMap(processor -> processor.getSupportedType().getResourceTypeId(), Function.identity()));
    }

    @Override
    public IScheduleResourceActionProcessor<?> get(final IScheduleResourceType resourceType) {
        return Optional.ofNullable(resourceType)
                .map(IScheduleResourceType::getResourceTypeId)
                .map(processorMap::get)
                .orElseThrow(() -> new IllegalArgumentException("Failed to find processor for type " + resourceType));
    }
}
