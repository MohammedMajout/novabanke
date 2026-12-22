package com.novabank.novabank.shared.api;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountLedger {
    Optional<AccountInfo> findByNumber(String accountNumber);

    void move(Long fromAccountId, Long toAccountId, BigDecimal amount, String reference, String label);
}
