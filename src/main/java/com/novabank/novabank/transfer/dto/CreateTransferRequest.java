package com.novabank.novabank.transfer.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateTransferRequest(
        @NotBlank @Pattern(regexp = "^NB[0-9]{12}$", message = "format attendu : NB suivi de 12 chiffres")
        String fromAccountNumber,

        @NotBlank @Pattern(regexp = "^NB[0-9]{12}$", message = "format attendu : NB suivi de 12 chiffres")
        String toAccountNumber,

        @NotNull @DecimalMin(value = "0.01", message = "le montant minimum est 0.01")
        @Digits(integer = 17, fraction = 2, message = "17 chiffres au maximum, 2 décimales au maximum")
        BigDecimal amount,

        @Size(max = 100) String label

) {
}
