package com.novabank.novabank.shared.audit;

import java.time.LocalDateTime;

public record AuditEvent(
        String action,
        String actor,
        String target,
        String details,
        boolean success,
        String errorType,
        String errorMessage,
        String ipAddress,
        LocalDateTime occurredAt
) {
}
