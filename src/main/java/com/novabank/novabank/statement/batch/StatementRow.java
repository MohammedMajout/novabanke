package com.novabank.novabank.statement.batch;

import java.math.BigDecimal;

public record StatementRow(
        String accountNumber, Long customerId, String currency,
        BigDecimal openingBalance, BigDecimal closingBalance,
        BigDecimal totalCredits, BigDecimal totalDebits,
        int creditCount, int debitCount
) {
}
