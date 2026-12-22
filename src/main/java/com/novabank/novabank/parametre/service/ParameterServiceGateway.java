package com.novabank.novabank.parametre.service;

import com.novabank.novabank.shared.api.ParameterGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ParameterServiceGateway implements ParameterGateway {

    private final ParameterService parameterService;

    public ParameterServiceGateway(ParameterService parameterService) {
        this.parameterService = parameterService;
    }

    @Override
    public BigDecimal getDecimal(String key) {
        String value = parameterService.findByKey(key).value();
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Le paramètre " + key + " n'est pas un nombre : " + value, e);
        }
    }

}
