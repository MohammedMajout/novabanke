package com.novabank.novabank.auth.service;

import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.repository.AppUserRepository;
import com.novabank.novabank.shared.event.CustomerRegistered;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CustomerLinkListener {

    private final AppUserRepository users;

    public CustomerLinkListener(AppUserRepository users) {
        this.users = users;
    }

    @EventListener
    @Transactional
    public void on(CustomerRegistered event) {
        AppUser user = users.findById(event.userId()).orElseThrow();
        user.linkCustomer(event.customerId());
    }
}
