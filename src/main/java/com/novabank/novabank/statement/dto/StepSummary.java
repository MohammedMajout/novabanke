package com.novabank.novabank.statement.dto;

import org.springframework.batch.core.step.StepExecution;

public record StepSummary(String name, String status, long read, long written, long filtered,
                          long skipped, long commits, long rollbacks) {

    public static StepSummary from(StepExecution s) {
        return new StepSummary(s.getStepName(), s.getStatus().name(), s.getReadCount(), s.getWriteCount(),
                s.getFilterCount(), s.getSkipCount(), s.getCommitCount(), s.getRollbackCount());
    }
}
