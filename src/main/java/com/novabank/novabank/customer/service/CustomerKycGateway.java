package com.novabank.novabank.customer.service;


import com.novabank.novabank.customer.entity.KycStatus;
import com.novabank.novabank.customer.repository.CustomerRepository;
import com.novabank.novabank.shared.api.KycGateway;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CustomerKycGateway implements KycGateway {


    private final CustomerRepository customers;

    public CustomerKycGateway(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isApproved(Long customerId) {
        return customers.findById(customerId)
                .map(customer -> customer.getKycStatus() == KycStatus.APPROVED)
                .orElse(false);
    }


}
