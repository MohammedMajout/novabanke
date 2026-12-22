package com.novabank.novabank.statement.batch;

public record AccountRef(Long id, String accountNumber, Long customerId, String currency) {
}
