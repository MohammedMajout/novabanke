package com.novabank.novabank.audit.entity;


import com.novabank.novabank.shared.audit.AuditEvent;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "AUDIT_LOG")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "OCCURRED_AT", nullable = false, updatable = false)
    private LocalDateTime occurredAt;

    @Column(name = "ACTOR", nullable = false, updatable = false, length = 100)
    private String actor;

    @Column(name = "ACTION", nullable = false, updatable = false, length = 60)
    private String action;

    @Column(name = "TARGET", updatable = false, length = 100)
    private String target;

    @Column(name = "DETAILS", updatable = false, length = 500)
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(name = "OUTCOME", nullable = false, updatable = false, length = 10)
    private AuditOutcome outcome;

    @Column(name = "ERROR_TYPE", updatable = false, length = 100)
    private String errorType;

    @Column(name = "ERROR_MESSAGE", updatable = false, length = 500)
    private String errorMessage;

    @Column(name = "IP_ADDRESS", updatable = false, length = 45)
    private String ipAddress;

    protected AuditLog() {
        // exigé par JPA
    }

    public AuditLog(AuditEvent event) {
        this.occurredAt = event.occurredAt();
        this.actor = event.actor() == null ? "unknown" : truncate(event.actor(), 100);
        this.action = truncate(event.action(), 60);
        this.target = truncate(event.target(), 100);
        this.details = truncate(event.details(), 500);
        this.outcome = event.success() ? AuditOutcome.SUCCESS : AuditOutcome.FAILURE;
        this.errorType = truncate(event.errorType(), 100);
        this.errorMessage = truncate(event.errorMessage(), 500);
        this.ipAddress = truncate(event.ipAddress(), 45);
    }

    // Les données viennent parfois de l'extérieur (nom d'utilisateur saisi) : on borne leur taille
    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public String getActor() {
        return actor;
    }

    public String getAction() {
        return action;
    }

    public String getTarget() {
        return target;
    }

    public String getDetails() {
        return details;
    }

    public AuditOutcome getOutcome() {
        return outcome;
    }

    public String getErrorType() {
        return errorType;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getIpAddress() {
        return ipAddress;
    }
}
