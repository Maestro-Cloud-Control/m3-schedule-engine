package io.maestro3.schedule.engine.model;

public enum ScheduleType {

    MY_RESOURCES_IN_REGION(2, true, true, false),
    RESOURCES_IN_REGION(1, true, true, false),
    MY_RESOURCES_WITH_TAG(4, true, true, false),
    RESOURCES_WITH_TAG(3, true, true, false),
    EXPIRATION(-1, false, true, true),
    EXCLUSION(-1, false, false, false),
    SPECIFIED_RESOURCES(5, true, true, false);

    private final int priority;
    private final boolean canBePeriodical;
    private final boolean requireJob;
    private final boolean singleExecution;

    ScheduleType(int priority, boolean canBePeriodical, boolean requireJob, boolean singleExecution) {
        this.priority = priority;
        this.canBePeriodical = canBePeriodical;
        this.requireJob = requireJob;
        this.singleExecution = singleExecution;
    }

    public boolean isMostPrioritized() {
        return priority == -1;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isCanBePeriodical() {
        return canBePeriodical;
    }

    public boolean isRequireJob() {
        return requireJob;
    }

    public boolean isSingleExecution() {
        return singleExecution;
    }
}
