package com.novabank.novabank.account.entity;

import com.novabank.novabank.shared.entity.AuditableEntity;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ACCOUNT")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "ACCOUNT_TYPE", discriminatorType = DiscriminatorType.STRING, length = 10)
public abstract class Account extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ACCOUNT_NUMBER", nullable = false, unique = true, updatable = false, length = 24)
    private String accountNumber;

    // Simple identifiant : le module account ne dépend pas de l'entité Customer
    @Column(name = "CUSTOMER_ID", nullable = false, updatable = false)
    private Long customerId;

    @Column(name = "CURRENCY", nullable = false, updatable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(name = "BALANCE", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO.setScale(2);

    protected Account() {
        // exigé par JPA
    }

    protected Account(String accountNumber, Long customerId, String currency) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.currency = currency;
    }

    // ----- Spécifique à chaque type de compte -----

    public abstract AccountType getType();

    /** Montant maximum débitable : solde + découvert autorisé pour un courant, solde seul pour un épargne. */
    public abstract BigDecimal getAvailableBalance();

    public BigDecimal getOverdraftLimit() {
        return null;
    }

    public BigDecimal getInterestRate() {
        return null;
    }
    public void credit(BigDecimal amount) {
        requirePositive(amount);
        if (status == AccountStatus.CLOSED) {
            throw new BusinessRuleException("ACCOUNT_CLOSED", "Le compte est clôturé");
        }
        balance = balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        requirePositive(amount);
        if (status != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("ACCOUNT_NOT_ACTIVE",
                    "Le compte n'est pas actif (statut : " + status + ")");
        }
        if (amount.compareTo(getAvailableBalance()) > 0) {
            throw new BusinessRuleException("INSUFFICIENT_FUNDS", "Solde insuffisant");
        }
        balance = balance.subtract(amount);
    }

    public void block() {
        if (status != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("ACCOUNT_INVALID_STATE", "Seul un compte actif peut être bloqué");
        }
        status = AccountStatus.BLOCKED;
    }

    public void unblock() {
        if (status != AccountStatus.BLOCKED) {
            throw new BusinessRuleException("ACCOUNT_INVALID_STATE", "Seul un compte bloqué peut être débloqué");
        }
        status = AccountStatus.ACTIVE;
    }

    public void close() {
        if (status == AccountStatus.CLOSED) {
            throw new BusinessRuleException("ACCOUNT_INVALID_STATE", "Le compte est déjà clôturé");
        }
        // signum() et compareTo() : jamais equals() pour comparer des BigDecimal (0.00 n'est pas égal à 0)
        if (balance.signum() != 0) {
            throw new BusinessRuleException("ACCOUNT_BALANCE_NOT_ZERO",
                    "Le solde doit être nul pour clôturer le compte");
        }
        status = AccountStatus.CLOSED;
    }

    private void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException("INVALID_AMOUNT", "Le montant doit être strictement positif");
        }
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCurrency() {
        return currency;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public BigDecimal getBalance() {
        return balance;
    }

}
