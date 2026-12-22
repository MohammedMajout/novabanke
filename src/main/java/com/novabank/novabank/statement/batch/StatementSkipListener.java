package com.novabank.novabank.statement.batch;

import com.novabank.novabank.statement.entity.AccountStatement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.stereotype.Component;


@Component
public class StatementSkipListener implements SkipListener<AccountRef, AccountStatement> {
    private static final Logger log = LoggerFactory.getLogger(StatementSkipListener.class);

    @Override
    public void onSkipInProcess(AccountRef account, Throwable t) {
        log.warn("Relevé IGNORÉ pour le compte {} : {}", account.accountNumber(), t.getMessage());
    }
}
