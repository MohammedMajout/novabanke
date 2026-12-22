package com.novabank.novabank.statement.dto;

import com.novabank.novabank.statement.entity.AccountStatement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StatementResponse(Long id, Long accountId, String accountNumber, String currency,
                                int year, int month, BigDecimal openingBalance, BigDecimal closingBalance,
                                BigDecimal totalCredits, BigDecimal totalDebits,
                                int creditCount, int debitCount, LocalDateTime generatedAt) {
    public static StatementResponse from(AccountStatement s) {
        return new StatementResponse(s.getId(), s.getAccountId(), s.getAccountNumber(), s.getCurrency(),
                s.getPeriodYear(), s.getPeriodMonth(), s.getOpeningBalance(), s.getClosingBalance(),
                s.getTotalCredits(), s.getTotalDebits(), s.getCreditCount(), s.getDebitCount(),
                s.getGeneratedAt());
    }
}
