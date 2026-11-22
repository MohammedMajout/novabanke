package com.novabank.novabank.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("SAVINGS")

public class SavingsAccount extends Account{
    @Column(name = "INTEREST_RATE", precision = 5, scale = 4)
    private BigDecimal interestRate;

    protected SavingsAccount() {
        // exigé par JPA
    }

    public SavingsAccount(String accountNumber, Long customerId, String currency, BigDecimal interestRate) {
        super(accountNumber, customerId, currency);
        this.interestRate = interestRate;
    }

    @Override
    public AccountType getType() {
        return AccountType.SAVINGS;
    }

    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance();
    }

    @Override
    public BigDecimal getInterestRate() {
        return interestRate;
    }
}
