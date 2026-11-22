package com.novabank.novabank.account.security;

import com.novabank.novabank.account.repository.AccountRepository;
import com.novabank.novabank.shared.security.CurrentUser;
import org.springframework.stereotype.Component;


@Component("accountSecurity")
public class AccountSecurity {
    private final AccountRepository accounts;
    private final CurrentUser currentUser;

    public AccountSecurity(AccountRepository accounts, CurrentUser currentUser) {
        this.accounts = accounts;
        this.currentUser = currentUser;
    }

    public boolean isOwner(Long accountId) {
        Long customerId = currentUser.customerId();
        return customerId != null && accounts.existsByIdAndCustomerId(accountId, customerId);
    }
}
