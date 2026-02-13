package io.maestro3.schedule.engine.service.job.processor.impl;

import io.maestro3.job.engine.exception.JobExecutionException;
import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.ScheduleResourceDto;
import io.maestro3.schedule.engine.resource.ScheduleResourcesInfo;
import io.maestro3.schedule.engine.resource.mapper.IScheduleResourceMapper;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceActionProcessor;
import io.maestro3.schedule.engine.resource.processor.IScheduleResourceProcessorFactory;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;

import java.util.Collection;
import java.util.Date;

public abstract class ScheduleSingleInvocationJobProcessor<TENANT, REGION, JOB_DATA, SCHEDULE, RESOURCE extends IScheduleResource>
        extends AbstractScheduleInvocationJobProcessor<TENANT, REGION, JOB_DATA, ScheduleEntity<SCHEDULE>, SCHEDULE, RESOURCE> {

    private final IScheduleResourceProcessorFactory processorFactory;

    protected ScheduleSingleInvocationJobProcessor(IScheduleResourceMapper<TENANT, REGION> resourceMapper,
                                                   IDbScheduleManagementService<SCHEDULE> managementService,
                                                   IScheduleAnalyzer<SCHEDULE> analyzer,
                                                   IScheduleResourceProcessorFactory processorFactory,
                                                   IJobDefinition<JOB_DATA> jobDefinition,
                                                   IScheduleResourceType resourceType) {
        super(resourceMapper, managementService, analyzer, jobDefinition, resourceType);
        this.processorFactory = processorFactory;
    }

    @Override
    public void executeInternally(final ScheduleEntity<SCHEDULE> schedule) throws JobExecutionException {
        final ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> scheduleResources = resourceMapper.getScheduleResources(schedule);
        final long oneHourAgo = new Date().getTime() - (60 * 60 * 1000);
        try {
            executeSchedule(scheduleResources, oneHourAgo);
        } catch (Exception e) {
            getLogger().error("Failed to execute schedule: {} - {}",
                    schedule.getTenantName(), schedule.getScheduleName(), e);
        }
    }

    @Override
    protected void executeOnResources(final ScheduleEntity<SCHEDULE> schedule, final Collection<RESOURCE> resources) {
        final IScheduleResourceActionProcessor<RESOURCE> resourceActionProcessor =
                (IScheduleResourceActionProcessor<RESOURCE>) processorFactory.get(schedule.getResourceType());
        for (final RESOURCE resource : resources) {
            resourceActionProcessor.execute(new ScheduleResourceDto<>(schedule, resource));
        }
    }

    @Override
    public boolean isBatchScheduleData() {
        return false;
    }
}
