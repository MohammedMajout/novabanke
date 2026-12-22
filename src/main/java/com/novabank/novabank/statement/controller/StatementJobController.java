package com.novabank.novabank.statement.controller;

import com.novabank.novabank.statement.dto.JobRunResponse;
import com.novabank.novabank.statement.dto.LaunchStatementJobRequest;
import com.novabank.novabank.statement.service.StatementJobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/statement-jobs")
@PreAuthorize("hasRole('ADMIN')")
public class StatementJobController {
    private final StatementJobService jobService;

    public StatementJobController(StatementJobService jobService) {
        this.jobService = jobService;
    }

    /** 202 Accepted : la demande est prise en compte, le traitement se poursuit en arrière-plan. */
    @PostMapping
    public ResponseEntity<JobRunResponse> launch(@Valid @RequestBody LaunchStatementJobRequest request,
                                                 Authentication authentication) {
        JobRunResponse response = jobService.launch(request.period(), authentication.getName());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{executionId}")
    public JobRunResponse status(@PathVariable long executionId) {
        return jobService.status(executionId);
    }
}
