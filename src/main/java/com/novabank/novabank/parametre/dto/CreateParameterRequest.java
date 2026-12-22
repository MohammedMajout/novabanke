package com.novabank.novabank.parametre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateParameterRequest (
    @NotBlank(message = "La clé est obligatoire")
    @Size(max = 100, message = "La clé ne doit pas dépasser 100 caractères")
    @Pattern(regexp = "^[A-Z0-9_.]+$", message = "La clé ne peut contenir que des majuscules, chiffres, '_' et '.'")
    String key,

    @NotBlank(message = "La valeur est obligatoire")
    @Size(max = 500, message = "La valeur ne doit pas dépasser 500 caractères")
    String value,

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    String description)
{
    }