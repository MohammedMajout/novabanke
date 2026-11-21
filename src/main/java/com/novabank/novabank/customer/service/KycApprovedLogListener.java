package com.novabank.novabank.customer.service;

import com.novabank.novabank.shared.event.KycApproved;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class KycApprovedLogListener {
    private static final Logger log = LoggerFactory.getLogger(KycApprovedLogListener.class);

    @EventListener
    public void on(KycApproved event) {
        log.info("Événement KycApproved reçu pour le client {}", event.customerId());
    }

}
