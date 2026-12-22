package com.novabank.novabank.statement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LaunchStatementJobRequest(@NotBlank @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "format attendu : AAAA-MM") String period) {

}
