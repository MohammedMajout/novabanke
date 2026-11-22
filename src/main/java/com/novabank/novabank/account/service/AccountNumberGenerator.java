package com.novabank.novabank.account.service;

import com.novabank.novabank.account.repository.AccountRepository;
import org.springframework.stereotype.Component;

@Component
public class AccountNumberGenerator {
    private final AccountRepository accounts;

    public AccountNumberGenerator(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public String next() {
        return String.format("NB%012d", accounts.nextAccountNumberSequence().longValueExact());
    }
}
