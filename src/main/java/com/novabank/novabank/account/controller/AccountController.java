package com.novabank.novabank.account.controller;

import com.novabank.novabank.account.dto.AccountResponse;
import com.novabank.novabank.account.dto.AmountRequest;
import com.novabank.novabank.account.dto.MovementResponse;
import com.novabank.novabank.account.dto.OpenAccountRequest;
import com.novabank.novabank.account.service.AccountService;
import com.novabank.novabank.shared.dto.PageResponse;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private static final String OWNER_OR_STAFF =
            "hasAnyRole('ADVISOR', 'ADMIN', 'AUDITOR') or @accountSecurity.isOwner(#id)";

    private final AccountService service;
    private final CurrentUser currentUser;

    public AccountController(AccountService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // ----- Côté client -----

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<AccountResponse> open(@Valid @RequestBody OpenAccountRequest request) {
        AccountResponse created = service.openAccount(requireCustomerId(), request.type());
        return ResponseEntity.created(URI.create("/api/v1/accounts/" + created.id())).body(created);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public List<AccountResponse> myAccounts() {
        return service.findByCustomer(requireCustomerId());
    }

    // ----- Consultation (propriétaire ou personnel) -----

    @GetMapping("/{id}")
    @PreAuthorize(OWNER_OR_STAFF)
    public AccountResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/movements")
    @PreAuthorize(OWNER_OR_STAFF)
    public PageResponse<MovementResponse> movements(
            @PathVariable Long id,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findMovements(id, pageable);
    }

    // ----- Côté personnel -----

    @GetMapping
    @PreAuthorize("hasAnyRole('ADVISOR', 'ADMIN', 'AUDITOR')")
    public List<AccountResponse> byCustomer(@RequestParam Long customerId) {
        return service.findByCustomer(customerId);
    }

    @PostMapping("/{id}/deposits")
    @PreAuthorize("hasRole('ADVISOR')")
    public AccountResponse deposit(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return service.deposit(id, request.amount(), request.label());
    }

    @PostMapping("/{id}/withdrawals")
    @PreAuthorize("hasRole('ADVISOR')")
    public AccountResponse withdraw(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return service.withdraw(id, request.amount(), request.label());
    }

    @PostMapping("/{id}/block")
    @PreAuthorize("hasRole('ADVISOR')")
    public AccountResponse block(@PathVariable Long id) {
        return service.block(id);
    }

    @PostMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADVISOR')")
    public AccountResponse unblock(@PathVariable Long id) {
        return service.unblock(id);
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole('ADVISOR')")
    public AccountResponse close(@PathVariable Long id) {
        return service.close(id);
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
