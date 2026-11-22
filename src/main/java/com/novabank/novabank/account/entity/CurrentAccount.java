package com.novabank.novabank.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CURRENT")
public class CurrentAccount extends Account{

    @Column(name = "OVERDRAFT_LIMIT", precision = 19, scale = 2)
    private BigDecimal overdraftLimit;

    protected CurrentAccount() {
        // exigé par JPA
    }

    public CurrentAccount(String accountNumber, Long customerId, String currency, BigDecimal overdraftLimit) {
        super(accountNumber, customerId, currency);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public AccountType getType() {
        return AccountType.CURRENT;
    }

    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance().add(overdraftLimit);
    }

    @Override
    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

}
