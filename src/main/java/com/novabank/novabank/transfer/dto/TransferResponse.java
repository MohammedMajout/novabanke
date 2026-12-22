package com.novabank.novabank.transfer.dto;

import com.novabank.novabank.transfer.entity.Transfer;
import com.novabank.novabank.transfer.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(

        Long id,
        String reference,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String currency,
        String label,
        TransferStatus status,
        String reviewReason,
        String rejectionReason,
        String reviewedBy,
        LocalDateTime reviewedAt,
        LocalDateTime executedAt,
        LocalDateTime createdAt
) {
    public static TransferResponse from(Transfer t) {
        return new TransferResponse(t.getId(), t.getReference(), t.getFromAccountNumber(),
                t.getToAccountNumber(), t.getAmount(), t.getCurrency(), t.getLabel(), t.getStatus(),
                t.getReviewReason(), t.getRejectionReason(), t.getReviewedBy(), t.getReviewedAt(),
                t.getExecutedAt(), t.getCreatedAt());
    }
}
