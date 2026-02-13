package io.maestro3.schedule.engine.service.job.processor.impl;

import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.task.ScheduleNextExecutionInfo;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.ScheduleResourcesInfo;
import io.maestro3.schedule.engine.resource.mapper.IScheduleResourceMapper;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.service.job.processor.IScheduleJobProcessor;
import io.maestro3.schedule.engine.utils.internal.CollectionUtils;
import io.maestro3.schedule.engine.utils.ScheduleEngineUtils;
import io.maestro3.schedule.engine.utils.internal.StringUtils;
import org.slf4j.Logger;

import java.util.Collection;

public abstract class AbstractScheduleInvocationJobProcessor<TENANT, REGION, JOB_DATA, PROCESSOR_DATA, SCHEDULE, RESOURCE extends IScheduleResource>
        implements IScheduleJobProcessor<JOB_DATA> {

    protected final IScheduleResourceMapper<TENANT, REGION> resourceMapper;
    protected final IDbScheduleManagementService<SCHEDULE> managementService;
    private final IScheduleAnalyzer<SCHEDULE> analyzer;
    private final IJobDefinition<JOB_DATA> jobDefinition;
    private final IScheduleResourceType resourceType;

    protected AbstractScheduleInvocationJobProcessor(IScheduleResourceMapper<TENANT, REGION> resourceMapper,
                                                     IDbScheduleManagementService<SCHEDULE> managementService,
                                                     IScheduleAnalyzer<SCHEDULE> analyzer,
                                                     IJobDefinition<JOB_DATA> jobDefinition,
                                                     IScheduleResourceType resourceType) {
        this.resourceMapper = resourceMapper;
        this.managementService = managementService;
        this.analyzer = analyzer;
        this.jobDefinition = jobDefinition;
        this.resourceType = resourceType;
    }

    @Override
    public void execute(JOB_DATA data) throws Exception {
        final PROCESSOR_DATA processorData = convert(data);
        executeInternally(processorData);
    }

    protected abstract PROCESSOR_DATA convert(JOB_DATA jobData);

    protected abstract void executeInternally(PROCESSOR_DATA processorData);

    protected void executeSchedule(final ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> scheduleInfo,
                                   final long startTime) throws Exception {
        final ScheduleEntity<SCHEDULE> schedule = scheduleInfo.getSchedule();
        if (StringUtils.isNotBlank(scheduleInfo.getInvalidScheduleMessage())) {
            handleInvalidSchedule(scheduleInfo);
            return;
        }

        final boolean skipSchedule = startTime >= schedule.getNextRun();
        if (skipSchedule) {
            getLogger().info("Schedule {} execution skipped", schedule.getScheduleName());
        } else {
            final TENANT tenant = scheduleInfo.getTenant();
            final Collection<RESOURCE> resources = scheduleInfo.getScheduleResources().getResources();
            final boolean skipExecution = checkForBlankExecution(tenant, schedule, resources);
            if (skipExecution) {
                return;
            }
            executeOnResources(schedule, resources);
            onScheduleInvocation(tenant, schedule, resources);
        }

        if (schedule.getScheduleType().isSingleExecution()) {
            managementService.removeSchedule(schedule.getTenantName(), schedule.getScheduleName());
            getLogger().info("Removed expiration schedule: {} - {}", schedule.getTenantName(), schedule.getScheduleName());
        } else {
            processNextExecution(schedule);
        }
    }

    protected void handleInvalidSchedule(final ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> scheduleInfo) {
        final ScheduleEntity<SCHEDULE> schedule = scheduleInfo.getSchedule();
        managementService.removeSchedule(schedule.getTenantName(), schedule.getScheduleName());
        getLogger().info("Removed schedule {}. Reason: {}", schedule.getScheduleName(), scheduleInfo.getInvalidScheduleMessage());
    }

    private boolean checkForBlankExecution(final TENANT tenant,
                                           final ScheduleEntity<SCHEDULE> schedule,
                                           final Collection<RESOURCE> resources) throws Exception {
        if (CollectionUtils.isNotEmpty(resources)) {
            managementService.removeEmptyMark(schedule);
            return false;
        }

        getLogger().info("No resources found for schedule: {} - {}", schedule.getTenantName(), schedule.getScheduleName());
        managementService.markAsEmpty(schedule);
        return onEmptySchedule(tenant, schedule);
    }

    protected abstract boolean onEmptySchedule(final TENANT tenant, final ScheduleEntity<SCHEDULE> schedule) throws Exception;

    protected abstract void executeOnResources(final ScheduleEntity<SCHEDULE> schedule, final Collection<RESOURCE> resources);

    protected abstract void onScheduleInvocation(final TENANT tenant, final ScheduleEntity<SCHEDULE> schedule, final Collection<RESOURCE> resources) throws Exception;

    private void processNextExecution(final ScheduleEntity<SCHEDULE> schedule) {
        final ScheduleNextExecutionInfo nextExecutionInfo = ScheduleEngineUtils.getNextRunInfo(schedule);
        ScheduleEntity<SCHEDULE> copySchedule = schedule.copy();
        copySchedule.withNextRun(nextExecutionInfo.getNextRun())
                .withNextAction(nextExecutionInfo.getNextAction())
                .withLastRun(System.currentTimeMillis());
        managementService.updateNextExecution(copySchedule);
        analyzer.processCreateSchedule(copySchedule);
    }

    protected abstract Logger getLogger();

    @Override
    public IJobDefinition<JOB_DATA> getJobDefinition() {
        return jobDefinition;
    }

    @Override
    public IScheduleResourceType getResourceType() {
        return resourceType;
    }
}
