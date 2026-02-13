package io.maestro3.schedule.engine.model.task;

public class ScheduleNextExecutionInfo {

    private final Long nextRun;
    private final IScheduleAction nextAction;

    public ScheduleNextExecutionInfo(Long nextRun, IScheduleAction nextAction) {
        this.nextRun = nextRun;
        this.nextAction = nextAction;
    }

    public Long getNextRun() {
        return nextRun;
    }

    public IScheduleAction getNextAction() {
        return nextAction;
    }
}
