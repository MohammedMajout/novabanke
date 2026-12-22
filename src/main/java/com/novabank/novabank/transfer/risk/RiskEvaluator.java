package com.novabank.novabank.transfer.risk;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RiskEvaluator {

    private final List<RiskRule> rules;

    // Spring injecte automatiquement TOUS les beans qui implémentent RiskRule
    public RiskEvaluator(List<RiskRule> rules) {
        this.rules = rules;
    }

    public List<String> evaluate(TransferContext context) {
        return rules.stream()
                .map(rule -> rule.evaluate(context))
                .flatMap(Optional::stream)
                .toList();
    }
}
