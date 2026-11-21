package com.novabank.novabank.customer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateCustomerRequest(
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "numéro de téléphone invalide") String phone,
        @NotNull @Valid AddressDto address
) {
}
