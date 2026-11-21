package com.novabank.novabank.customer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotNull @Past LocalDate birthDate,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]{6,12}$", message = "6 à 12 lettres ou chiffres") String nationalId,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "numéro de téléphone invalide") String phone,
        @NotNull @Valid AddressDto address
)
{
}
