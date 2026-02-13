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
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.service.IScheduleDispatcher;

import java.util.Collection;
import java.util.Date;
import java.util.List;

public abstract class ScheduleListInvocationJobProcessor<TENANT, REGION, JOB_DATA, SCHEDULE, RESOURCE extends IScheduleResource>
        extends AbstractScheduleInvocationJobProcessor<TENANT, REGION, JOB_DATA, List<ScheduleEntity<SCHEDULE>>, SCHEDULE, RESOURCE> {

    private final IScheduleDispatcher dispatcher;

    protected ScheduleListInvocationJobProcessor(IDbScheduleManagementService<SCHEDULE> managementService,
                                                 IScheduleAnalyzer<SCHEDULE> analyzer,
                                                 IScheduleResourceMapper<TENANT, REGION> resourceMapper,
                                                 IScheduleDispatcher dispatcher,
                                                 IJobDefinition<JOB_DATA> jobDefinition,
                                                 IScheduleResourceType resourceType) {
        super(resourceMapper, managementService, analyzer, jobDefinition, resourceType);
        this.dispatcher = dispatcher;
    }

    @Override
    public void executeInternally(List<ScheduleEntity<SCHEDULE>> schedules) throws JobExecutionException {
        final Collection<ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE>> scheduleResources = resourceMapper.getScheduleResources(schedules);
        final long oneHourAgo = new Date().getTime() - (60 * 60 * 1000);
        for (final ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> scheduleInfo : scheduleResources) {
            final ScheduleEntity<SCHEDULE> schedule = scheduleInfo.getSchedule();
            getLogger().info("Processing schedule: {} - {}", schedule.getTenantName(),
                    schedule.getScheduleName());
            try {
                executeSchedule(scheduleInfo, oneHourAgo);
            } catch (Exception e) {
                getLogger().error("Failed to execute schedule: {} - {}",
                        schedule.getTenantName(), schedule.getScheduleName(), e);
            }
        }
    }

    @Override
    protected void executeOnResources(ScheduleEntity<SCHEDULE> schedule, Collection<RESOURCE> resources) {
        for (final RESOURCE resource : resources) {
            dispatcher.execute(new ScheduleResourceDto<>(schedule, resource));
        }
    }

    @Override
    public boolean isBatchScheduleData() {
        return true;
    }
}