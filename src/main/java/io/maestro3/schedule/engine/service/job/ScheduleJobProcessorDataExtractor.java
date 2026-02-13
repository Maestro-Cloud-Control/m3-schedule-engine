package io.maestro3.schedule.engine.service.job;

import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.service.job.processor.IScheduleJobProcessor;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ScheduleJobProcessorDataExtractor {

    public ScheduleJobProcessorDataExtractor(List<IScheduleJobProcessor<?>> scheduleJobProcessors,
                                             ScheduleJobProcessorDataHolder dataHolder) {
        final Map<String, Boolean> scheduleProcessorBatchDataStatuses = scheduleJobProcessors.stream()
                .collect(Collectors.toMap(processor -> processor.getJobDefinition().getProcessorType(),
                        IScheduleJobProcessor::isBatchScheduleData));
        dataHolder.setScheduleProcessorBatchDataStatuses(scheduleProcessorBatchDataStatuses);
        final Map<String, IJobDefinition<?>> jobDefinitions = scheduleJobProcessors.stream()
                .collect(Collectors.toMap(processor -> processor.getResourceType().getResourceTypeId(), IScheduleJobProcessor::getJobDefinition));
        dataHolder.setJobDefinitions(jobDefinitions);
    }
}
