package io.maestro3.schedule.engine.interfaces;

import io.maestro3.job.engine.IDbJobService;
import io.maestro3.job.engine.model.IJob;
import io.maestro3.job.engine.model.IJobDefinition;

import java.util.Date;

public interface IDbScheduleJobService<OPERATION> extends IDbJobService<OPERATION> {

    IJob<OPERATION> getJobById(String jobId);

    void dropJob(String jobId);

    void updateJobData(String jobId, Object data);

    <DATA> IJob<OPERATION> addPostponedJob(IJobDefinition<DATA> jobDefinition, DATA data, Date date);

    <DATA> IJob<OPERATION> getJobByTypeAndNextRun(IJobDefinition<DATA> jobDefinition, Date date);
}
