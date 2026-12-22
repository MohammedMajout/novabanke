package com.novabank.novabank.transfer.risk;

import java.util.Optional;

public interface RiskRule {
    Optional<String> evaluate(TransferContext context);

}
