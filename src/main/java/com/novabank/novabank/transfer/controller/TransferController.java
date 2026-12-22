package com.novabank.novabank.transfer;

import com.novabank.novabank.shared.dto.PageResponse;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.security.CurrentUser;
import com.novabank.novabank.transfer.dto.CreateTransferRequest;
import com.novabank.novabank.transfer.dto.RejectTransferRequest;
import com.novabank.novabank.transfer.dto.TransferResponse;
import com.novabank.novabank.transfer.entity.TransferStatus;
import com.novabank.novabank.transfer.service.TransferOutcome;
import com.novabank.novabank.transfer.service.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {
    private final TransferService service;
    private final CurrentUser currentUser;

    public TransferController(TransferService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // ----- Côté client -----

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TransferResponse> create(
            @RequestHeader("Idempotency-Key")
            @NotBlank @Size(min = 8, max = 64) @Pattern(regexp = "^[A-Za-z0-9_-]+$") String idempotencyKey,
            @Valid @RequestBody CreateTransferRequest request) {
        TransferOutcome outcome = service.createTransfer(requireCustomerId(), idempotencyKey, request);
        // 201 pour un nouveau virement, 200 pour un rejeu (même résultat, rien n'est refait)
        HttpStatus status = outcome.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(outcome.transfer());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public PageResponse<TransferResponse> myTransfers(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findByCustomer(requireCustomerId(), pageable);
    }

    // ----- Côté analyste de risque et personnel -----

    @GetMapping
    @PreAuthorize("hasAnyRole('RISK_ANALYST', 'ADMIN', 'AUDITOR')")
    public PageResponse<TransferResponse> list(
            @RequestParam(required = false) TransferStatus status,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findAll(status, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RISK_ANALYST', 'ADVISOR', 'ADMIN', 'AUDITOR')")
    public TransferResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('RISK_ANALYST')")
    public TransferResponse approve(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.approve(id, jwt.getSubject());
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('RISK_ANALYST')")
    public TransferResponse reject(@PathVariable Long id,
                                   @Valid @RequestBody RejectTransferRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return service.reject(id, jwt.getSubject(), request.reason());
    }

    private Long requireCustomerId() {
        Long customerId = currentUser.customerId();
        if (customerId == null) {
            throw new BusinessRuleException("CUSTOMER_PROFILE_REQUIRED",
                    "Créez votre profil client puis reconnectez-vous");
        }
        return customerId;
    }


}



