package com.novabank.novabank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AmountRequest (


    @NotNull @DecimalMin(value = "0.01", message = "le montant minimum est 0.01")
     @Digits(integer = 17, fraction = 2, message = "17 chiffres au maximum, 2 décimales au maximum")
                             BigDecimal amount,

     @Size(max = 200) String label){
}
