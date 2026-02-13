package io.maestro3.schedule.engine.model;

import io.maestro3.schedule.engine.model.resource.ScheduleResourceLocationInfo;
import io.maestro3.schedule.engine.model.resource.ScheduleResourceTag;
import io.maestro3.schedule.engine.model.task.IScheduleAction;
import io.maestro3.schedule.engine.model.task.IScheduledTaskDescriptor;
import io.maestro3.schedule.engine.resource.IScheduleResourceType;

import java.util.Objects;
import java.util.Set;

public class ScheduleEntity<SCHEDULE> {

    private SCHEDULE originalSchedule;

    private String tenantName;
    private String regionName;
    private String scheduleName;
    private String displayName;
    private IScheduledTaskDescriptor taskDescriptor;
    private ScheduleType scheduleType;
    private String owner;
    private Long nextRun;
    private IScheduleAction nextAction;
    private Long lastRun;
    private ScheduleResourceTag tag;
    private String executionJobId;
    private int blankExecutionCount;
    private boolean empty;
    private IScheduleResourceType resourceType;
    private Set<ScheduleResourceLocationInfo> resourceLocationInfos;

    public SCHEDULE getOriginalSchedule() {
        return originalSchedule;
    }

    public ScheduleEntity<SCHEDULE> withOriginalSchedule(SCHEDULE originalSchedule) {
        this.originalSchedule = originalSchedule;
        return this;
    }

    public String getTenantName() {
        return tenantName;
    }

    public ScheduleEntity<SCHEDULE> withTenantName(String tenantName) {
        this.tenantName = tenantName;
        return this;
    }

    public String getRegionName() {
        return regionName;
    }

    public ScheduleEntity<SCHEDULE> withRegionName(String regionName) {
        this.regionName = regionName;
        return this;
    }

    public String getScheduleName() {
        return scheduleName;
    }

    public ScheduleEntity<SCHEDULE> withScheduleName(String scheduleName) {
        this.scheduleName = scheduleName;
        return this;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ScheduleEntity<SCHEDULE> withDisplayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    public IScheduledTaskDescriptor getTaskDescriptor() {
        return taskDescriptor;
    }

    public ScheduleEntity<SCHEDULE> withTaskDescriptor(IScheduledTaskDescriptor taskDescriptor) {
        this.taskDescriptor = taskDescriptor;
        return this;
    }

    public boolean isPeriodical() {
        return taskDescriptor.isPeriodical();
    }

    public ScheduleType getScheduleType() {
        return scheduleType;
    }

    public ScheduleEntity<SCHEDULE> withScheduleType(ScheduleType scheduleType) {
        this.scheduleType = scheduleType;
        return this;
    }

    public String getOwner() {
        return owner;
    }

    public ScheduleEntity<SCHEDULE> withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public Long getNextRun() {
        return nextRun;
    }

    public ScheduleEntity<SCHEDULE> withNextRun(Long nextRun) {
        this.nextRun = nextRun;
        return this;
    }

    public IScheduleAction getNextAction() {
        return nextAction;
    }

    public ScheduleEntity<SCHEDULE> withNextAction(IScheduleAction nextAction) {
        this.nextAction = nextAction;
        return this;
    }

    public Long getLastRun() {
        return lastRun;
    }

    public ScheduleEntity<SCHEDULE> withLastRun(Long lastRun) {
        this.lastRun = lastRun;
        return this;
    }

    public ScheduleResourceTag getTag() {
        return tag;
    }

    public ScheduleEntity<SCHEDULE> withTag(ScheduleResourceTag tag) {
        this.tag = tag;
        return this;
    }

    public String getExecutionJobId() {
        return executionJobId;
    }

    public ScheduleEntity<SCHEDULE> withExecutionJobId(String executionJobId) {
        this.executionJobId = executionJobId;
        return this;
    }

    public int getBlankExecutionCount() {
        return blankExecutionCount;
    }

    public ScheduleEntity<SCHEDULE> withBlankExecutionCount(int blankExecutionCount) {
        this.blankExecutionCount = blankExecutionCount;
        return this;
    }

    public boolean isEmpty() {
        return empty;
    }

    public ScheduleEntity<SCHEDULE> withEmpty(boolean empty) {
        this.empty = empty;
        return this;
    }

    public IScheduleResourceType getResourceType() {
        return resourceType;
    }

    public ScheduleEntity<SCHEDULE> withResourceType(IScheduleResourceType resourceType) {
        this.resourceType = resourceType;
        return this;
    }

    public Set<ScheduleResourceLocationInfo> getResourceLocationInfos() {
        return resourceLocationInfos;
    }

    public ScheduleEntity<SCHEDULE> withResourceLocationInfos(Set<ScheduleResourceLocationInfo> resourceLocationInfos) {
        this.resourceLocationInfos = resourceLocationInfos;
        return this;
    }

    public boolean isOverride(final ScheduleEntity<?> potentialOverride) {
        if (!Objects.equals(resourceType, potentialOverride.getResourceType())) {
            return false;
        }
        if (this.scheduleType.isMostPrioritized()) {
            return false;
        }
        if (potentialOverride.getScheduleType().isMostPrioritized()) {
            return true;
        }
        return this.getPriority() < potentialOverride.getPriority();
    }

    public int getPriority() {
        return isPeriodical() ? scheduleType.getPriority() + 10 : scheduleType.getPriority();
    }

    public ScheduleEntity<SCHEDULE> copy() {
        return new ScheduleEntity<SCHEDULE>()
                .withOriginalSchedule(this.originalSchedule)
                .withTenantName(this.tenantName)
                .withRegionName(this.regionName)
                .withScheduleName(this.scheduleName)
                .withDisplayName(this.displayName)
                .withTaskDescriptor(this.taskDescriptor)
                .withScheduleType(this.scheduleType)
                .withOwner(this.owner)
                .withNextRun(this.nextRun)
                .withNextAction(this.nextAction)
                .withLastRun(this.lastRun)
                .withTag(this.tag)
                .withExecutionJobId(this.executionJobId)
                .withBlankExecutionCount(this.blankExecutionCount)
                .withEmpty(this.empty)
                .withResourceType(this.resourceType)
                .withResourceLocationInfos(
                        this.resourceLocationInfos != null ? Set.copyOf(this.resourceLocationInfos) : null
                );
    }
}
