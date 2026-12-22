package com.novabank.novabank.statement.controller;

import com.novabank.novabank.statement.dto.StatementResponse;
import com.novabank.novabank.statement.service.StatementQueryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts/{accountId}/statements")
public class StatementController {
    private static final String OWNER_OR_STAFF =
            "hasAnyRole('ADVISOR','ADMIN') or @accountSecurity.isOwner(#accountId)";

    private final StatementQueryService queryService;

    public StatementController(StatementQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @PreAuthorize(OWNER_OR_STAFF)
    public List<StatementResponse> list(@PathVariable Long accountId) {
        return queryService.list(accountId);
    }

    @GetMapping("/{year}/{month}")
    @PreAuthorize(OWNER_OR_STAFF)
    public StatementResponse get(@PathVariable Long accountId, @PathVariable int year, @PathVariable int month) {
        return queryService.get(accountId, year, month);
    }
}
