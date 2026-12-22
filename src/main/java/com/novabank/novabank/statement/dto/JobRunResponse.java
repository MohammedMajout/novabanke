package com.novabank.novabank.statement.dto;

import org.springframework.batch.core.job.JobExecution;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record JobRunResponse(Long executionId, String period, String status, String exitCode,
                             LocalDateTime startTime, LocalDateTime endTime, List<StepSummary> steps) {
    public static JobRunResponse from(JobExecution e) {
        List<StepSummary> steps = new ArrayList<>(e.getStepExecutions()).stream()
                .map(StepSummary::from).toList();
        return new JobRunResponse(e.getId(), e.getJobParameters().getString("period"), e.getStatus().name(),
                e.getExitStatus().getExitCode(), e.getStartTime(), e.getEndTime(), steps);
    }
}
