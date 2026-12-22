package com.novabank.novabank.audit.controller;

import com.novabank.novabank.audit.dto.AuditLogFilter;
import com.novabank.novabank.audit.dto.AuditLogResponse;
import com.novabank.novabank.audit.entity.AuditOutcome;
import com.novabank.novabank.audit.service.AuditQueryService;
import com.novabank.novabank.shared.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/audit-logs")
@PreAuthorize("hasAnyRole('AUDITOR', 'ADMIN')")
public class AuditLogController {
    private final AuditQueryService service;

    public AuditLogController(AuditQueryService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<AuditLogResponse> search(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) AuditOutcome outcome,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = {"occurredAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return service.search(new AuditLogFilter(actor, action, outcome, from, to), pageable);
    }
}
