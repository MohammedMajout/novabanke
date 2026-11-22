package com.novabank.novabank.account.dto;

import com.novabank.novabank.account.entity.AccountType;
import jakarta.validation.constraints.NotNull;

public record OpenAccountRequest(@NotNull AccountType type) {
}
