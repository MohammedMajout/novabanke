package com.novabank.novabank.transfer.entity;

import com.novabank.novabank.shared.api.AccountInfo;

import java.math.BigDecimal;

public record TransferDraft(
        Long fromCustomerId,
        String idempotencyKey,
        AccountInfo from,
        AccountInfo to,
        BigDecimal amount,
        String label) {
}
