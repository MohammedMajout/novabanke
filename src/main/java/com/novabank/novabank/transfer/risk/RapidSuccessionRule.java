package com.novabank.novabank.transfer.risk;

import com.novabank.novabank.transfer.repository.TransferRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RapidSuccessionRule implements RiskRule{
    private static final int MAX_RECENT_TRANSFERS = 3;
    private static final int WINDOW_MINUTES = 10;

    private final TransferRepository transfers;

    public RapidSuccessionRule(TransferRepository transfers) {
        this.transfers = transfers;
    }

    @Override
    public Optional<String> evaluate(TransferContext context) {
        long recent = transfers.countByFromAccountIdAndCreatedAtAfter(
                context.fromAccountId(), context.now().minusMinutes(WINDOW_MINUTES));
        return recent >= MAX_RECENT_TRANSFERS ? Optional.of("RAPID_SUCCESSION") : Optional.empty();
    }

}
