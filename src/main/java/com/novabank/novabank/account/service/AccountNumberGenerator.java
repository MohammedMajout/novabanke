package com.novabank.novabank.account.service;

import org.springframework.stereotype.Component;

@Component
public class AccountNumberGenerator {
    private final AccountNumberSequence sequence;

    public AccountNumberGenerator(AccountNumberSequence sequence) {
        this.sequence = sequence;
    }

    public String next() {
        return String.format("NB%012d", sequence.next());
    }
}
