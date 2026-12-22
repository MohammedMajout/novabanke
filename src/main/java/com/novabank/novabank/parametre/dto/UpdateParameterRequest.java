package com.novabank.novabank.parametre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateParameterRequest (
        @NotBlank(message = "La valeur est obligatoire")
        @Size(max = 500, message = "La valeur ne doit pas dépasser 500 caractères")
        String value,

        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description
)
{}
