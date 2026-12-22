package com.novabank.novabank.audit.service;

import com.novabank.novabank.audit.entity.AuditLog;
import com.novabank.novabank.audit.repository.AuditLogRepository;
import com.novabank.novabank.shared.audit.AuditEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditLogRepository logs;

    public AuditService(AuditLogRepository logs) {
        this.logs = logs;
    }

    /**
     * REQUIRES_NEW : la trace est enregistrée dans sa propre transaction.
     * Si l'opération métier est annulée (rollback), la trace de la tentative reste.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditEvent event) {
        logs.save(new AuditLog(event));
    }
}
