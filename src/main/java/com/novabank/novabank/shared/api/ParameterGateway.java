package com.novabank.novabank.shared.api;

import java.math.BigDecimal;

public interface ParameterGateway {
    BigDecimal getDecimal(String key);

}
