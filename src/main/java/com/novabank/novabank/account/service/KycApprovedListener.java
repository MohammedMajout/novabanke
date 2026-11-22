package com.novabank.novabank.account.service;

import com.novabank.novabank.shared.event.KycApproved;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;


@Component
public class KycApprovedListener {
    private final AccountService accountService;

    public KycApprovedListener(AccountService accountService) {
        this.accountService = accountService;
    }

    // Réagit seulement si l'approbation a bien été validée en base (AFTER_COMMIT)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(KycApproved event) {
        accountService.openFirstAccount(event.customerId());
    }
}
