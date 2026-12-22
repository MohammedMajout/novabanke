package com.novabank.novabank.transfer.risk;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferContext(
        Long fromCustomerId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        LocalDateTime now

) {
}
