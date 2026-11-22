package com.novabank.novabank.account.service;

import com.novabank.novabank.account.entity.Account;
import com.novabank.novabank.account.entity.AccountType;
import com.novabank.novabank.account.entity.CurrentAccount;
import com.novabank.novabank.account.entity.SavingsAccount;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AccountFactory {
    private static final String DEFAULT_CURRENCY = "MAD";
    private static final BigDecimal DEFAULT_OVERDRAFT = new BigDecimal("0.00");
    private static final BigDecimal DEFAULT_SAVINGS_RATE = new BigDecimal("0.0250");

    private final AccountNumberGenerator numberGenerator;

    public AccountFactory(AccountNumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    public Account create(AccountType type, Long customerId) {
        String number = numberGenerator.next();
        return switch (type) {
            case CURRENT -> new CurrentAccount(number, customerId, DEFAULT_CURRENCY, DEFAULT_OVERDRAFT);
            case SAVINGS -> new SavingsAccount(number, customerId, DEFAULT_CURRENCY, DEFAULT_SAVINGS_RATE);
        };
    }
}
