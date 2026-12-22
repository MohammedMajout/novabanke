package com.novabank.novabank.audit.dto;

import com.novabank.novabank.audit.entity.AuditOutcome;

import java.time.LocalDate;

public record AuditLogFilter (String actor, String action, AuditOutcome outcome, LocalDate from, LocalDate to){
}
