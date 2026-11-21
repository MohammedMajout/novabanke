package com.novabank.novabank.auth.Dto;

import com.novabank.novabank.auth.entity.RoleName;
import jakarta.validation.constraints.*;

public record CreateUserRequest(
        @NotBlank @Size(min = 3, max = 50)
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "lettres, chiffres, point, tiret et underscore uniquement")
        String username,

        @NotBlank @Email @Size(max = 150)
        String email,

        @NotBlank @Size(min = 8, max = 72)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "doit contenir au moins une lettre et un chiffre")
        String password,

        @NotNull
        RoleName role)
{
}
