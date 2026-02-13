package io.maestro3.schedule.engine.service.impl;

import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.service.IScheduleDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceProcessorFactory;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;

import java.util.concurrent.Executor;

public class ScheduleThreadDispatcher implements IScheduleDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(ScheduleThreadDispatcher.class);

    private final Executor executor;
    private final IScheduleResourceProcessorFactory scheduleExecutorFactory;

    public ScheduleThreadDispatcher(Executor executor,
                                    IScheduleResourceProcessorFactory scheduleExecutorFactory) {
        this.executor = executor;
        this.scheduleExecutorFactory = scheduleExecutorFactory;
    }

    @Override
    public <RESOURCE extends IScheduleResource> void execute(final ScheduleResourceDto<RESOURCE> dto) {
        executor.execute(new ExecutorTask<>(dto));
    }

    private class ExecutorTask<RESOURCE extends IScheduleResource> implements Runnable {
        private final ScheduleResourceDto<RESOURCE> dto;

        ExecutorTask(ScheduleResourceDto<RESOURCE> dto) {
            this.dto = dto;
        }

        @Override
        public void run() {
            try {
                final IScheduleResourceType resourceType = dto.getSchedule().getResourceType();
                final IScheduleResourceActionProcessor<RESOURCE> resourceActionProcessor =
                        (IScheduleResourceActionProcessor<RESOURCE>) scheduleExecutorFactory.get(resourceType);
                resourceActionProcessor.execute(dto);
            } catch (Exception exception) {
                LOG.error("Failed to process schedule {} execution in tenant {}. ", dto.getSchedule().getScheduleName(),
                        dto.getSchedule().getTenantName());
            }
        }
    }
}
