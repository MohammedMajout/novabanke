package com.novabank.novabank.auth.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank
    @Size(min = 3, max = 50)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "lettres, chiffres, point, tiret et underscore uniquement")
    String username,

    @NotBlank @Email
    @Size(max = 150)
    String email,

    // 72 = limite de BCrypt en octets
    @NotBlank @Size(min = 8, max = 72)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "doit contenir au moins une lettre et un chiffre")
    String password){
}
