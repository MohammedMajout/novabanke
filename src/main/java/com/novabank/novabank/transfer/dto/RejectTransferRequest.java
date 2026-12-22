package com.novabank.novabank.transfer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectTransferRequest(@NotBlank @Size(max = 500) String reason) {
}
