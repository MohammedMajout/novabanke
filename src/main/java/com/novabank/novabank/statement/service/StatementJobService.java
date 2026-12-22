package com.novabank.novabank.statement.service;

import com.novabank.novabank.shared.audit.Audited;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.exception.ConflictException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import com.novabank.novabank.statement.dto.JobRunResponse;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;

import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.batch.core.repository.explore.JobExplorer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class StatementJobService {
    private final JobLauncher jobLauncher;
    private final Job monthlyStatementJob;
    private final JobExplorer jobExplorer;

    public StatementJobService(JobLauncher jobLauncher,
                               @Qualifier("monthlyStatementJob") Job monthlyStatementJob,
                               JobExplorer jobExplorer) {
        this.jobLauncher = jobLauncher;
        this.monthlyStatementJob = monthlyStatementJob;
        this.jobExplorer = jobExplorer;
    }

    @Audited(action = "STATEMENT_JOB_LAUNCH", target = "'period:' + #p0")
    public JobRunResponse launch(String period, String triggeredBy) {
        JobParameters parameters = new JobParametersBuilder()
                .addString("period", period, true)             // IDENTIFIANT : définit la JobInstance
                .addString("triggeredBy", triggeredBy, false)  // informatif : ne change pas l'identité
                .toJobParameters();
        try {
            JobExecution execution = jobLauncher.run(monthlyStatementJob, parameters);
            return JobRunResponse.from(execution);
        } catch (JobInstanceAlreadyCompleteException e) {
            throw new ConflictException("STATEMENT_ALREADY_GENERATED",
                    "Les relevés de " + period + " ont déjà été générés");
        } catch (JobExecutionAlreadyRunningException e) {
            throw new ConflictException("STATEMENT_JOB_RUNNING",
                    "La génération des relevés de " + period + " est déjà en cours");
        } catch (InvalidJobParametersException e) {
            throw new BusinessRuleException("INVALID_PERIOD", e.getMessage());
        } catch (JobRestartException e) {
            throw new ConflictException("STATEMENT_JOB_RESTART_FAILED", e.getMessage());
        }
    }

    public JobRunResponse status(long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) {
            throw new ResourceNotFoundException("JobExecution", String.valueOf(executionId));
        }
        return JobRunResponse.from(execution);
    }
}
