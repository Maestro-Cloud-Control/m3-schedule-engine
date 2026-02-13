package io.maestro3.schedule.engine.utils;

import io.maestro3.schedule.engine.exception.ScheduleManagementException;
import io.maestro3.schedule.engine.model.ScheduleEntity;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import io.maestro3.schedule.engine.model.task.IScheduledTaskDescriptor;
import io.maestro3.schedule.engine.model.task.ScheduleNextExecutionInfo;
import io.maestro3.schedule.engine.utils.internal.StringUtils;
import org.quartz.CronExpression;

import java.text.ParseException;
import java.util.Collections;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

public final class ScheduleEngineUtils {

    private ScheduleEngineUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static boolean isAffectedByTag(final ScheduleResourceTag scheduleTag, final ScheduleResourceTag resourceTag) {
        final boolean keysEqual = Objects.equals(scheduleTag.getKey(), resourceTag.getKey());
        if (!keysEqual) {
            return false;
        }
        if (StringUtils.isBlank(scheduleTag.getValue())) {
            return true;
        }
        return Objects.equals(scheduleTag.getValue(), resourceTag.getValue());
    }

    public static boolean isTypeParamsMatch(final ScheduleEntity<?> schedule, final ScheduleEntity<?> possiblyOverriddenSchedule) {
        switch (schedule.getScheduleType()) {
            case MY_RESOURCES_WITH_TAG:
            case RESOURCES_WITH_TAG:
                return ScheduleEngineUtils.isAffectedByTag(schedule.getTag(), possiblyOverriddenSchedule.getTag());
            case SPECIFIED_RESOURCES:
                return getResourceIds(schedule).containsAll(getResourceIds(possiblyOverriddenSchedule));
            default:
                return true;
        }
    }

    public static Set<String> getResourceIds(final ScheduleEntity<?> schedule) {
        return Optional.ofNullable(schedule)
                .map(ScheduleEntity::getResourceLocationInfos)
                .orElse(Collections.emptySet())
                .stream()
                .map(ScheduleResourceLocationInfo::getResourceId)
                .collect(Collectors.toSet());
    }

    public static ScheduleNextExecutionInfo getNextRunInfo(final ScheduleEntity<?> schedule) {
        final Date currentDate = new Date();
        final IScheduledTaskDescriptor taskDescriptor = schedule.getTaskDescriptor();
        return taskDescriptor.getNextExecutionInfo(currentDate);
    }

    public static Date getNextRunDate(final String cronExpression, final Date date) throws ScheduleManagementException {
        try {
            final CronExpression cron = new CronExpression(cronExpression);
            cron.setTimeZone(TimeZone.getTimeZone("UTC"));
            return cron.getNextValidTimeAfter(date);
        } catch (ParseException e) {
            throw new ScheduleManagementException("[UserSchedule]: Can't get next run time of cron: " + cronExpression
                    + " Error message: " + e.getMessage(), e);
        }
    }
}
