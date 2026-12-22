package com.novabank.novabank.transfer.entity;

public enum TransferStatus {
    PENDING_REVIEW, COMPLETED, REJECTED;

    public boolean canTransitionTo(TransferStatus next) {
        return this == PENDING_REVIEW && (next == COMPLETED || next == REJECTED);
    }
}
