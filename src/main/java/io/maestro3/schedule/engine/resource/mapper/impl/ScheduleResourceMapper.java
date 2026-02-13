package io.maestro3.schedule.engine.resource.mapper.impl;

import io.maestro3.schedule.engine.exception.InvalidScheduleException;
import io.maestro3.schedule.engine.interfaces.IDbScheduleManagementService;
import io.maestro3.schedule.engine.interfaces.IScheduleRegionProvider;
import io.maestro3.schedule.engine.interfaces.IScheduleResourceService;
import io.maestro3.schedule.engine.interfaces.IScheduleTenantProvider;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.resource.IScheduleResource;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;
import io.maestro3.schedule.engine.resource.IScheduleResources;
import io.maestro3.schedule.engine.resource.ScheduleResources;
import io.maestro3.schedule.engine.resource.ScheduleResourcesInfo;
import io.maestro3.schedule.engine.resource.mapper.IScheduleResourceMapper;
import io.maestro3.schedule.engine.utils.internal.CollectionUtils;
import io.maestro3.schedule.engine.utils.ScheduleEngineUtils;
import io.maestro3.schedule.engine.utils.internal.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ScheduleResourceMapper<TENANT, REGION> implements IScheduleResourceMapper<TENANT, REGION> {

    private static final Logger LOG = LoggerFactory.getLogger(ScheduleResourceMapper.class);

    private final IDbScheduleManagementService<?> managementService;
    private final IScheduleTenantProvider<TENANT> tenantProvider;
    private final IScheduleRegionProvider<TENANT, REGION> regionProvider;
    private final Map<String, IScheduleResourceService<TENANT, REGION, ?>> resourceServices;

    public ScheduleResourceMapper(IDbScheduleManagementService<?> managementService,
                                  IScheduleTenantProvider<TENANT> tenantProvider,
                                  IScheduleRegionProvider<TENANT, REGION> regionProvider,
                                  List<IScheduleResourceService<TENANT, REGION, ?>> resourceServices) {
        this.managementService = managementService;
        this.tenantProvider = tenantProvider;
        this.regionProvider = regionProvider;
        this.resourceServices = resourceServices.stream()
                .collect(Collectors.toMap(service -> service.getResourceType().getResourceTypeId(), Function.identity()));
    }

    @Override
    public <SCHEDULE, RESOURCE extends IScheduleResource> ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> getScheduleResources(final ScheduleEntity<SCHEDULE> schedule) {
        LOG.info("Describing schedule resources: {} - {}({})", schedule.getTenantName(),
                schedule.getScheduleName(), schedule.getNextAction().getActionId());
        try {
            final TENANT tenant = tenantProvider.getTenant(schedule);
            final REGION region = regionProvider.getRegion(schedule, tenant);
            return getResourcesInfo(tenant, region, schedule);
        } catch (Exception e) {
            LOG.error("Failed to describe resources. Schedule: {} - {}", schedule.getTenantName(),
                    schedule.getScheduleName(), e);
            return null;
        }
    }

    private <SCHEDULE, RESOURCE extends IScheduleResource> ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> getResourcesInfo(
            TENANT tenant, REGION region, final ScheduleEntity<SCHEDULE> schedule) {
        try {
            final IScheduleResources<RESOURCE> resources = getResources(tenant, region, schedule);
            return new ScheduleResourcesInfo<>(tenant, region, schedule, resources);
        } catch (InvalidScheduleException e) {
            return new ScheduleResourcesInfo<>(tenant, region, schedule, e.getMessage());
        }
    }

    @Override
    public <SCHEDULE, RESOURCE extends IScheduleResource> Collection<ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE>> getScheduleResources(
            final Collection<ScheduleEntity<SCHEDULE>> schedules) {
        if (CollectionUtils.isEmpty(schedules)) {
            return Collections.emptyList();
        }

        final List<ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE>> infos = new ArrayList<>();
        for (ScheduleEntity<SCHEDULE> schedule : schedules) {
            final ScheduleResourcesInfo<TENANT, REGION, SCHEDULE, RESOURCE> info = getScheduleResources(schedule);
            if (info != null) {
                infos.add(info);
            }
        }
        return infos;
    }

    private <RESOURCE extends IScheduleResource> IScheduleResources<RESOURCE> getResources(final TENANT tenant,
                                                                                           final REGION region,
                                                                                           final ScheduleEntity<?> schedule) {
        final IScheduleResourceType resourceType = schedule.getResourceType();
        final IScheduleResourceService<TENANT, REGION, RESOURCE> resourceService =
                (IScheduleResourceService<TENANT, REGION, RESOURCE>) resourceServices.get(resourceType.getResourceTypeId());
        try {
            final Collection<RESOURCE> allScheduleResources = resourceService.getResources(tenant, region, schedule);
            if (CollectionUtils.isEmpty(allScheduleResources)) {
                return new ScheduleResources<>(resourceType);
            }

            long start = System.currentTimeMillis();
            final Collection<RESOURCE> scheduleAffectedResources = getOnlyAffectedResources(schedule, allScheduleResources);
            long end = System.currentTimeMillis();
            LOG.debug("Schedule with name {} will be executed on {} resources, {} milliseconds spent on cleaning resources affected by" +
                    " schedules with higher priority.", schedule.getScheduleName(), scheduleAffectedResources.size(), end - start);
            final Collection<RESOURCE> acceptedResources = resourceService.acceptResourcesForScheduleExecution(schedule, scheduleAffectedResources);
            return new ScheduleResources<>(resourceType, acceptedResources);
        } catch (InvalidScheduleException e) {
            throw e;
        } catch (Exception e) {
            LOG.error("Failed to describe instances. Schedule: {} - {}", schedule.getTenantName(),
                    schedule.getScheduleName(), e);
        }
        return new ScheduleResources<>(resourceType);
    }

    private <RESOURCE extends IScheduleResource, SCHEDULE> Collection<RESOURCE> getOnlyAffectedResources(final ScheduleEntity<SCHEDULE> schedule,
                                                                                                         final Collection<RESOURCE> allScheduleResources) {
        if (schedule.getScheduleType().isMostPrioritized() || CollectionUtils.isEmpty(allScheduleResources)) {
            return allScheduleResources;
        }

        final Collection<ScheduleEntity<?>> potentialOverrideSchedules = managementService.getSchedulesByTenantAndRegion(schedule);
        if (CollectionUtils.isEmpty(potentialOverrideSchedules)) {
            return allScheduleResources;
        }
        final Collection<ScheduleEntity<?>> morePrioritizedSchedules = potentialOverrideSchedules.stream()
                .filter(schedule::isOverride)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(morePrioritizedSchedules)) {
            return allScheduleResources;
        }

        return allScheduleResources.stream()
                .filter(resource -> !isResourceAffectedBySchedules(resource, morePrioritizedSchedules))
                .collect(Collectors.toList());
    }

    private <RESOURCE extends IScheduleResource> boolean isResourceAffectedBySchedules(final RESOURCE resource,
                                                                                       final Collection<ScheduleEntity<?>> schedules) {
        return schedules.stream()
                .anyMatch(schedule -> isResourceAffectedBySchedule(resource, schedule));
    }

    private <RESOURCE extends IScheduleResource> boolean isResourceAffectedBySchedule(final RESOURCE resource,
                                                                                      final ScheduleEntity<?> schedule) {
        if (!Objects.equals(resource.getTenantName(), schedule.getTenantName())) {
            return false;
        }
        if (StringUtils.isNotBlank(resource.getRegionName())
                && !Objects.equals(resource.getRegionName(), schedule.getRegionName())) {
            return false;
        }
        switch (schedule.getScheduleType()) {
            case EXCLUSION:
            case EXPIRATION:
            case SPECIFIED_RESOURCES:
                return ScheduleEngineUtils.getResourceIds(schedule).contains(resource.getResourceId());
            case RESOURCES_IN_REGION:
                return true;
            case MY_RESOURCES_IN_REGION:
                return Objects.equals(resource.getResourceOwner(), schedule.getOwner());
            case RESOURCES_WITH_TAG:
                return checkTags(schedule.getTag(), resource.getResourceTags());
            case MY_RESOURCES_WITH_TAG:
                return Objects.equals(resource.getResourceOwner(), schedule.getOwner())
                        && checkTags(schedule.getTag(), resource.getResourceTags());
            default:
                throw new IllegalArgumentException("Unknown schedule type: " + schedule.getScheduleType());
        }
    }

    private boolean checkTags(final ScheduleResourceTag scheduleTag, final Collection<ScheduleResourceTag> resourceTags) {
        if (scheduleTag == null || CollectionUtils.isEmpty(resourceTags)) {
            return false;
        }
        return resourceTags.stream()
                .anyMatch(resourceTag -> ScheduleEngineUtils.isAffectedByTag(scheduleTag, resourceTag));
    }
}
