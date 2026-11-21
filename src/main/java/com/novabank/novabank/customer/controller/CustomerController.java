package com.novabank.novabank.customer.controller;


import com.novabank.novabank.customer.dto.CreateCustomerRequest;
import com.novabank.novabank.customer.dto.CustomerResponse;
import com.novabank.novabank.customer.dto.RejectKycRequest;
import com.novabank.novabank.customer.dto.UpdateCustomerRequest;
import com.novabank.novabank.customer.entity.KycStatus;
import com.novabank.novabank.customer.service.CustomerService;
import com.novabank.novabank.shared.dto.PageResponse;
import com.novabank.novabank.shared.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private final CustomerService service;
    private final CurrentUser currentUser;

    public CustomerController(CustomerService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CustomerResponse> createMyProfile(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse created = service.createProfile(currentUser.userId(), request);
        return ResponseEntity.created(URI.create("/api/v1/customers/me")).body(created);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public CustomerResponse getMyProfile() {
        return service.getMyProfile(currentUser.userId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public CustomerResponse updateMyProfile(@Valid @RequestBody UpdateCustomerRequest request) {
        return service.updateMyProfile(currentUser.userId(), request);
    }

    // ----- Côté conseiller / administrateur -----

    @GetMapping
    @PreAuthorize("hasAnyRole('ADVISOR', 'ADMIN')")
    public PageResponse<CustomerResponse> list(
            @RequestParam(required = false) KycStatus kycStatus,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findAll(kycStatus, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADVISOR', 'ADMIN')")
    public CustomerResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/{id}/kyc/approve")
    @PreAuthorize("hasRole('ADVISOR')")
    public CustomerResponse approve(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        CustomerResponse customerResponse = service.approveKyc(id, jwt.getSubject());
        return customerResponse;
    }

    @PostMapping("/{id}/kyc/reject")
    @PreAuthorize("hasRole('ADVISOR')")
    public CustomerResponse reject(@PathVariable Long id,
                                   @Valid @RequestBody RejectKycRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return service.rejectKyc(id, jwt.getSubject(), request.reason());
    }

}
