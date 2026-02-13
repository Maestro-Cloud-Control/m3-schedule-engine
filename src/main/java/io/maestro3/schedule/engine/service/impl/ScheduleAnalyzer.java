package io.maestro3.schedule.engine.service.impl;

import com.fasterxml.jackson.databind.JavaType;
import io.maestro3.job.engine.model.IJob;
import io.maestro3.job.engine.model.IJobDefinition;
import io.maestro3.schedule.engine.interfaces.IDbScheduleJobService;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.ScheduleType;
import io.maestro3.schedule.engine.service.IScheduleAnalyzer;
import io.maestro3.schedule.engine.service.job.ScheduleJobProcessorDataHolder;
import io.maestro3.schedule.engine.utils.internal.CollectionUtils;
import io.maestro3.schedule.engine.utils.internal.JsonUtils;
import io.maestro3.schedule.engine.utils.ScheduleEngineUtils;
import io.maestro3.schedule.engine.utils.internal.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

public class ScheduleAnalyzer<SCHEDULE> implements IScheduleAnalyzer<SCHEDULE> {

    private final IDbScheduleManagementService<SCHEDULE> managementService;
    private final IDbScheduleJobService<?> jobService;
    private final ScheduleJobProcessorDataHolder dataExtractor;
    private final BiPredicate<SCHEDULE, SCHEDULE> comparator;
    private final Collection<ScheduleEntity<SCHEDULE>> schedulesToCreate = new ArrayList<>();
    private final JavaType batchJobDataType;

    public ScheduleAnalyzer(IDbScheduleManagementService<SCHEDULE> managementService,
                            IDbScheduleJobService<?> jobService,
                            ScheduleJobProcessorDataHolder dataExtractor,
                            BiPredicate<SCHEDULE, SCHEDULE> comparator,
                            Class<SCHEDULE> scheduleClass) {
        this.managementService = managementService;
        this.jobService = jobService;
        this.dataExtractor = dataExtractor;
        this.comparator = comparator;
        this.batchJobDataType = JsonUtils.constructParametricType(List.class, scheduleClass);
    }

    @Override
    public void processSchedules() {
        final Collection<ScheduleEntity<SCHEDULE>> listToProcess;
        synchronized (schedulesToCreate) {
            listToProcess = new ArrayList<>(schedulesToCreate);
            this.schedulesToCreate.clear();
        }
        if (CollectionUtils.isEmpty(listToProcess)) {
            return;
        }
        processCreateSchedule(listToProcess);
    }

    @Override
    public void processCreateSchedule(final ScheduleEntity<SCHEDULE> schedule) {
        synchronized (schedulesToCreate) {
            if (schedule.getScheduleType().isRequireJob()) {
                schedulesToCreate.add(schedule);
            }
        }
    }

    @Override
    public void processRemoveSchedule(final ScheduleEntity<SCHEDULE> schedule) {
        final String executionArn = schedule.getExecutionJobId();
        if (StringUtils.isBlank(executionArn)) {
            return;
        }

        createJobsForOverriddenSchedules(schedule);
        removeScheduleJob(schedule);
    }

    private void createJobsForOverriddenSchedules(final ScheduleEntity<SCHEDULE> schedule) {
        if (!schedule.isPeriodical()) {
            return;
        }

        final Collection<ScheduleEntity<SCHEDULE>> possiblyOverriddenSchedules = managementService.getPossiblyOverriddenSchedules(schedule);
        if (CollectionUtils.isEmpty(possiblyOverriddenSchedules)) {
            return;
        }

        for (final ScheduleEntity<SCHEDULE> possiblyOverriddenSchedule : possiblyOverriddenSchedules) {
            if (possiblyOverriddenSchedule.isPeriodical()) {
                continue;
            }
            final boolean typeParamMatches = ScheduleEngineUtils.isTypeParamsMatch(schedule, possiblyOverriddenSchedule);
            if (typeParamMatches) {
                processCreateSchedule(possiblyOverriddenSchedule);
            }
        }
    }

    private void removeScheduleJob(final ScheduleEntity<SCHEDULE> schedule) {
        final String executionArn = schedule.getExecutionJobId();
        if (StringUtils.isBlank(executionArn)) {
            return;
        }

        final IJob<?> existingJob = jobService.getJobById(executionArn);
        if (existingJob == null) {
            return;
        }

        final String processorType = existingJob.getType();
        final boolean batchDataProcessor = dataExtractor.isBatchDataProcessor(processorType);
        if (batchDataProcessor) {
            final List<SCHEDULE> existingScheduleData = JsonUtils.parseJson(existingJob.getData(), batchJobDataType);
            if (existingScheduleData.size() == 1) {
                jobService.dropJob(executionArn);
            } else {
                existingScheduleData.removeIf(
                        s -> comparator.test(s, schedule.getOriginalSchedule()));
                jobService.updateJobData(executionArn, existingScheduleData);
            }
        } else {
            jobService.dropJob(executionArn);
        }
    }

    private void processCreateSchedule(final Collection<ScheduleEntity<SCHEDULE>> schedulesToCreate) {
        final List<ScheduleEntity<SCHEDULE>> newPeriodicalSchedules = schedulesToCreate.stream()
                .filter(ScheduleEntity::isPeriodical)
                .collect(Collectors.toList());
        final Collection<ScheduleEntity<SCHEDULE>> potentialSchedulesToOverride = managementService.getPotentialSchedulesToOverride(newPeriodicalSchedules);
        final Map<String, Map<ScheduleType, Collection<ScheduleEntity<SCHEDULE>>>> potentialSchedulesToOverrideMap = mapSchedules(potentialSchedulesToOverride);
        for (final ScheduleEntity<SCHEDULE> scheduleToCreate : schedulesToCreate) {
            overrideSchedules(scheduleToCreate, potentialSchedulesToOverrideMap);
            final Date nextRun = new Date(scheduleToCreate.getNextRun());
            final IJobDefinition<?> scheduleJobDefinition = dataExtractor.getScheduleJobDefinition(scheduleToCreate.getResourceType());
            final boolean batchDataProcessor = dataExtractor.isBatchDataProcessor(scheduleJobDefinition.getProcessorType());
            final String executionJobId;
            if (batchDataProcessor) {
                final IJob<?> existingJob = jobService.getJobByTypeAndNextRun(scheduleJobDefinition, nextRun);
                if (existingJob != null) {
                    String data = existingJob.getData();
                    final List<SCHEDULE> existingScheduleData = JsonUtils.parseJson(data, batchJobDataType);
                    existingScheduleData.add(scheduleToCreate.getOriginalSchedule());
                    executionJobId = existingJob.getId();
                    jobService.updateJobData(executionJobId, existingScheduleData);
                } else {
                    executionJobId = jobService.addPostponedJob((IJobDefinition<List<SCHEDULE>>) scheduleJobDefinition,
                            Collections.singletonList(scheduleToCreate.getOriginalSchedule()), nextRun).getId();
                }
            } else {
                executionJobId = jobService.addPostponedJob((IJobDefinition<SCHEDULE>) scheduleJobDefinition, scheduleToCreate.getOriginalSchedule(), nextRun).getId();
            }

            managementService.setExecutionJobId(scheduleToCreate, executionJobId);
        }
    }

    private void overrideSchedules(final ScheduleEntity<SCHEDULE> scheduleToCreate,
                                   final Map<String, Map<ScheduleType, Collection<ScheduleEntity<SCHEDULE>>>> potentialSchedulesToOverrideMap) {
        final String key = buildCompoundTenantRegionResourceTypeKey(scheduleToCreate);
        final Map<ScheduleType, Collection<ScheduleEntity<SCHEDULE>>> potentialSchedulesToOverrideByLocation = potentialSchedulesToOverrideMap.get(key);
        if (CollectionUtils.isEmpty(potentialSchedulesToOverrideByLocation)) {
            return;
        }
        final Collection<ScheduleEntity<SCHEDULE>> potentialSchedulesToOverrideByType =
                potentialSchedulesToOverrideByLocation.get(scheduleToCreate.getScheduleType());
        if (CollectionUtils.isEmpty(potentialSchedulesToOverrideByType)) {
            return;
        }
        for (final ScheduleEntity<SCHEDULE> potentialScheduleToOverride : potentialSchedulesToOverrideByType) {
            final boolean typeParamsMatch = ScheduleEngineUtils.isTypeParamsMatch(scheduleToCreate, potentialScheduleToOverride);
            if (typeParamsMatch) {
                removeScheduleJob(potentialScheduleToOverride);
                managementService.removeExecutionJobId(potentialScheduleToOverride);
            }
        }
    }

    private Map<String, Map<ScheduleType, Collection<ScheduleEntity<SCHEDULE>>>> mapSchedules(
            final Collection<ScheduleEntity<SCHEDULE>> schedules) {
        if (CollectionUtils.isEmpty(schedules)) {
            return Collections.emptyMap();
        }

        final Map<String, Map<ScheduleType, Collection<ScheduleEntity<SCHEDULE>>>> result = new HashMap<>();
        for (final ScheduleEntity<SCHEDULE> schedule : schedules) {
            final String key = buildCompoundTenantRegionResourceTypeKey(schedule);
            final Map<ScheduleType, Collection<ScheduleEntity<SCHEDULE>>> schedulesByLocation = result.computeIfAbsent(key, k -> new HashMap<>());
            schedulesByLocation.computeIfAbsent(schedule.getScheduleType(), t -> new ArrayList<>()).add(schedule);
        }
        return result;
    }

    private String buildCompoundTenantRegionResourceTypeKey(final ScheduleEntity<?> schedule) {
        return String.format("tenant:%s;region:%s;resource:%s", schedule.getTenantName(), schedule.getRegionName(), schedule.getResourceType());
    }
}
