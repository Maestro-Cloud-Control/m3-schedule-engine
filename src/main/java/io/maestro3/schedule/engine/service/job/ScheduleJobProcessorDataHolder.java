package io.maestro3.schedule.engine.service.job;

import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;

import java.util.Map;
import java.util.Optional;

public class ScheduleJobProcessorDataHolder {

    private Map<String, Boolean> scheduleProcessorBatchDataStatuses;
    private Map<String, IJobDefinition<?>> jobDefinitions;

    void setScheduleProcessorBatchDataStatuses(Map<String, Boolean> scheduleProcessorBatchDataStatuses) {
        this.scheduleProcessorBatchDataStatuses = scheduleProcessorBatchDataStatuses;
    }

    void setJobDefinitions(Map<String, IJobDefinition<?>> jobDefinitions) {
        this.jobDefinitions = jobDefinitions;
    }

    public boolean isBatchDataProcessor(final String processorType) {
        return Optional.ofNullable(scheduleProcessorBatchDataStatuses.get(processorType))
                .orElseThrow(() -> new IllegalStateException("No processor found for schedule processor type: " + processorType));
    }

    public IJobDefinition<?> getScheduleJobDefinition(final IScheduleResourceType resourceType) {
        return jobDefinitions.get(resourceType.getResourceTypeId());
    }
}
