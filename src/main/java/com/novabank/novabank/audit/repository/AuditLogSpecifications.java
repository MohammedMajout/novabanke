package com.novabank.novabank.audit.repository;

import com.novabank.novabank.audit.entity.AuditLog;
import com.novabank.novabank.audit.entity.AuditOutcome;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class AuditLogSpecifications {
    private AuditLogSpecifications() {
    }

    public static Specification<AuditLog> hasActor(String actor) {
        return (root, query, cb) -> isBlank(actor) ? cb.conjunction() : cb.equal(root.get("actor"), actor);
    }

    public static Specification<AuditLog> hasAction(String action) {
        return (root, query, cb) -> isBlank(action) ? cb.conjunction() : cb.equal(root.get("action"), action);
    }

    public static Specification<AuditLog> hasOutcome(AuditOutcome outcome) {
        return (root, query, cb) -> outcome == null ? cb.conjunction() : cb.equal(root.get("outcome"), outcome);
    }

    public static Specification<AuditLog> occurredFrom(LocalDate from) {
        return (root, query, cb) -> from == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.<LocalDateTime>get("occurredAt"), from.atStartOfDay());
    }

    /** « jusqu'à » inclut toute la journée indiquée. */
    public static Specification<AuditLog> occurredUntil(LocalDate to) {
        return (root, query, cb) -> to == null
                ? cb.conjunction()
                : cb.lessThan(root.<LocalDateTime>get("occurredAt"), to.plusDays(1).atStartOfDay());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
