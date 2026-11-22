package com.novabank.novabank.account.dto;

import com.novabank.novabank.account.entity.AccountMovement;
import com.novabank.novabank.account.entity.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovementResponse(
        Long id,
        MovementType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String label,
        String reference,
        LocalDateTime createdAt
) {
    public static MovementResponse from(AccountMovement m) {
        return new MovementResponse(m.getId(), m.getType(), m.getAmount(), m.getBalanceAfter(),
                m.getLabel(), m.getReference(), m.getCreatedAt());
    }
}
