package com.novabank.novabank.shared.security;

public interface CurrentUser {

    Long userId();

    Long customerId();

    boolean hasRole(String role);
}
