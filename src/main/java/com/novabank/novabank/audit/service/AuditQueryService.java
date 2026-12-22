package com.novabank.novabank.audit.service;

import com.novabank.novabank.audit.dto.AuditLogFilter;
import com.novabank.novabank.audit.dto.AuditLogResponse;
import com.novabank.novabank.audit.entity.AuditLog;
import com.novabank.novabank.audit.repository.AuditLogRepository;
import com.novabank.novabank.audit.repository.AuditLogSpecifications;
import com.novabank.novabank.shared.audit.Audited;
import com.novabank.novabank.shared.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuditQueryService {
    private final AuditLogRepository logs;

    public AuditQueryService(AuditLogRepository logs) {
        this.logs = logs;
    }

    // On audite aussi ceux qui consultent l'audit
    @Audited(action = "AUDIT_LOG_SEARCH", details = "'filter=' + #filter")
    public PageResponse<AuditLogResponse> search(AuditLogFilter filter, Pageable pageable) {
        Specification<AuditLog> spec = Specification
                .where(AuditLogSpecifications.hasActor(filter.actor()))
                .and(AuditLogSpecifications.hasAction(filter.action()))
                .and(AuditLogSpecifications.hasOutcome(filter.outcome()))
                .and(AuditLogSpecifications.occurredFrom(filter.from()))
                .and(AuditLogSpecifications.occurredUntil(filter.to()));

        Page<AuditLog> page = logs.findAll(spec , pageable);
        return PageResponse.from(page.map(AuditLogResponse::from));
    }
}
