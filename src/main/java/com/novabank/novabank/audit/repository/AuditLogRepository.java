package com.novabank.novabank.audit.repository;

import com.novabank.novabank.audit.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AuditLogRepository extends JpaRepository<AuditLog ,Long> , JpaSpecificationExecutor<AuditLog> {
}
