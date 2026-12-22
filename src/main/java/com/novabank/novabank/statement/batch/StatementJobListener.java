package com.novabank.novabank.statement.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class StatementJobListener implements JobExecutionListener{

    private static final Logger log = LoggerFactory.getLogger(StatementJobListener.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job relevés : démarrage (exécution {}, période {})",
                jobExecution.getId(), jobExecution.getJobParameters().getString("period"));
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("Job relevés : terminé avec le statut {}", jobExecution.getStatus());
        for (StepExecution step : jobExecution.getStepExecutions()) {
            Duration duration = (step.getStartTime() != null && step.getEndTime() != null)
                    ? Duration.between(step.getStartTime(), step.getEndTime()) : Duration.ZERO;
            log.info("  step {} : {} | lus={} écrits={} filtrés={} ignorés={} commits={} rollbacks={} ({} ms)",
                    step.getStepName(), step.getStatus(), step.getReadCount(), step.getWriteCount(),
                    step.getFilterCount(), step.getSkipCount(), step.getCommitCount(),
                    step.getRollbackCount(), duration.toMillis());
        }
    }

}
