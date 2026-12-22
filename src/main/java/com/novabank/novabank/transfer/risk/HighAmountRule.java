package com.novabank.novabank.transfer.risk;

import com.novabank.novabank.shared.api.ParameterGateway;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class HighAmountRule implements RiskRule {
    private static final String THRESHOLD_KEY = "TRANSFER.OTP_THRESHOLD";

    private final ParameterGateway parameters;

    public HighAmountRule(ParameterGateway parameters) {
        this.parameters = parameters;
    }

    @Override
    public Optional<String> evaluate(TransferContext context) {
        if (context.amount().compareTo(parameters.getDecimal(THRESHOLD_KEY)) > 0) {
            return Optional.of("HIGH_AMOUNT");
        }
        return Optional.empty();
    }
}
