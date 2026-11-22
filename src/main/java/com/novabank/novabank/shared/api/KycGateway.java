package com.novabank.novabank.shared.api;

public interface KycGateway {
    boolean isApproved(Long customerId);
}
