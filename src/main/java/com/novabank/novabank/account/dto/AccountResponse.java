package com.novabank.novabank.account.dto;

import com.novabank.novabank.account.entity.Account;
import com.novabank.novabank.account.entity.AccountStatus;
import com.novabank.novabank.account.entity.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType type,
        Long customerId,
        String currency,
        AccountStatus status,
        BigDecimal balance,
        BigDecimal availableBalance,
        BigDecimal overdraftLimit,
        BigDecimal interestRate,
        LocalDateTime createdAt
) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getType(), a.getCustomerId(),
                a.getCurrency(), a.getStatus(), a.getBalance(), a.getAvailableBalance(),
                a.getOverdraftLimit(), a.getInterestRate(), a.getCreatedAt());
    }
}
