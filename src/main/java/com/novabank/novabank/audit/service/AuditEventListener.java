package com.novabank.novabank.audit.service;

import com.novabank.novabank.shared.audit.AuditEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AuditEventListener {
    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditService auditService;

    public AuditEventListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @EventListener
    public void on(AuditEvent event) {
        try {
            auditService.record(event);
        } catch (Exception e) {
            // Choix assumé : une panne d'audit ne bloque pas l'opération métier, mais elle est bruyante
            log.error("Échec d'enregistrement de l'audit {} par {}", event.action(), event.actor(), e);
        }
    }
}
