package com.novabank.novabank.audit.dto;

import com.novabank.novabank.audit.entity.AuditLog;
import com.novabank.novabank.audit.entity.AuditOutcome;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        LocalDateTime occurredAt,
        String actor,
        String action,
        String target,
        String details,
        AuditOutcome outcome,
        String errorType,
        String errorMessage,
        String ipAddress
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getOccurredAt(), log.getActor(), log.getAction(),
                log.getTarget(), log.getDetails(), log.getOutcome(), log.getErrorType(),
                log.getErrorMessage(), log.getIpAddress());
    }

}
