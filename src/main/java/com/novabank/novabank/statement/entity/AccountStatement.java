package com.novabank.novabank.statement.entity;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@Table(name = "ACCOUNT_STATEMENT")
public class AccountStatement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ACCOUNT_ID", nullable = false, updatable = false)
    private Long accountId;

    @Column(name = "ACCOUNT_NUMBER", nullable = false, updatable = false, length = 24)
    private String accountNumber;

    @Column(name = "CUSTOMER_ID", nullable = false, updatable = false)
    private Long customerId;

    @Column(name = "CURRENCY", nullable = false, updatable = false, length = 3)
    private String currency;

    @Column(name = "PERIOD_YEAR", nullable = false, updatable = false)
    private int periodYear;

    @Column(name = "PERIOD_MONTH", nullable = false, updatable = false)
    private int periodMonth;

    @Column(name = "OPENING_BALANCE", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal openingBalance;

    @Column(name = "CLOSING_BALANCE", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal closingBalance;

    @Column(name = "TOTAL_CREDITS", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal totalCredits;

    @Column(name = "TOTAL_DEBITS", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal totalDebits;

    @Column(name = "CREDIT_COUNT", nullable = false, updatable = false)
    private int creditCount;

    @Column(name = "DEBIT_COUNT", nullable = false, updatable = false)
    private int debitCount;

    @Column(name = "GENERATED_AT", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    @Column(name = "JOB_EXECUTION_ID", updatable = false)
    private Long jobExecutionId;

    protected AccountStatement() {
        // exigé par JPA
    }

    public static AccountStatement of(Long accountId, String accountNumber, Long customerId, String currency,
                                      YearMonth period, BigDecimal opening, BigDecimal closing,
                                      BigDecimal totalCredits, BigDecimal totalDebits,
                                      int creditCount, int debitCount, Long jobExecutionId) {
        AccountStatement s = new AccountStatement();
        s.accountId = accountId;
        s.accountNumber = accountNumber;
        s.customerId = customerId;
        s.currency = currency;
        s.periodYear = period.getYear();
        s.periodMonth = period.getMonthValue();
        s.openingBalance = opening.setScale(2);
        s.closingBalance = closing.setScale(2);
        s.totalCredits = totalCredits.setScale(2);
        s.totalDebits = totalDebits.setScale(2);
        s.creditCount = creditCount;
        s.debitCount = debitCount;
        s.generatedAt = LocalDateTime.now();
        s.jobExecutionId = jobExecutionId;
        return s;
    }

    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public String getAccountNumber() { return accountNumber; }
    public Long getCustomerId() { return customerId; }
    public String getCurrency() { return currency; }
    public int getPeriodYear() { return periodYear; }
    public int getPeriodMonth() { return periodMonth; }
    public BigDecimal getOpeningBalance() { return openingBalance; }
    public BigDecimal getClosingBalance() { return closingBalance; }
    public BigDecimal getTotalCredits() { return totalCredits; }
    public BigDecimal getTotalDebits() { return totalDebits; }
    public int getCreditCount() { return creditCount; }
    public int getDebitCount() { return debitCount; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public Long getJobExecutionId() { return jobExecutionId; }
}
