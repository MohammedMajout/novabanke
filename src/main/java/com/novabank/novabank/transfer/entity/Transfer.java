package com.novabank.novabank.transfer.entity;

import com.novabank.novabank.shared.entity.AuditableEntity;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "TRANSFER")
public class Transfer extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "IDEMPOTENCY_KEY", nullable = false, updatable = false, length = 64)
    private String idempotencyKey;

    @Column(name = "FROM_CUSTOMER_ID", nullable = false, updatable = false)
    private Long fromCustomerId;

    @Column(name = "FROM_ACCOUNT_ID", nullable = false, updatable = false)
    private Long fromAccountId;

    @Column(name = "TO_ACCOUNT_ID", nullable = false, updatable = false)
    private Long toAccountId;

    @Column(name = "FROM_ACCOUNT_NUMBER", nullable = false, updatable = false, length = 24)
    private String fromAccountNumber;

    @Column(name = "TO_ACCOUNT_NUMBER", nullable = false, updatable = false, length = 24)
    private String toAccountNumber;

    @Column(name = "AMOUNT", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY", nullable = false, updatable = false, length = 3)
    private String currency;

    @Column(name = "LABEL", updatable = false, length = 100)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private TransferStatus status;

    @Column(name = "REVIEW_REASON", length = 500)
    private String reviewReason;

    @Column(name = "REJECTION_REASON", length = 500)
    private String rejectionReason;

    @Column(name = "REVIEWED_BY", length = 100)
    private String reviewedBy;

    @Column(name = "REVIEWED_AT")
    private LocalDateTime reviewedAt;

    @Column(name = "EXECUTED_AT")
    private LocalDateTime executedAt;

    protected Transfer() {
        // exigé par JPA
    }

    private Transfer(TransferDraft draft, TransferStatus status) {
        this.idempotencyKey = draft.idempotencyKey();
        this.fromCustomerId = draft.fromCustomerId();
        this.fromAccountId = draft.from().id();
        this.toAccountId = draft.to().id();
        this.fromAccountNumber = draft.from().accountNumber();
        this.toAccountNumber = draft.to().accountNumber();
        this.amount = draft.amount();
        this.currency = draft.from().currency();
        this.label = (draft.label() == null || draft.label().isBlank()) ? null : draft.label().trim();
        this.status = status;
    }

    // ----- Fabriques statiques : le nom dit ce qui se passe -----

    /** Virement exécuté immédiatement. */
    public static Transfer executed(TransferDraft draft) {
        Transfer transfer = new Transfer(draft, TransferStatus.COMPLETED);
        transfer.executedAt = LocalDateTime.now();
        return transfer;
    }

    /** Virement suspect : enregistré mais pas encore exécuté. */
    public static Transfer heldForReview(TransferDraft draft, String reviewReason) {
        Transfer transfer = new Transfer(draft, TransferStatus.PENDING_REVIEW);
        transfer.reviewReason = reviewReason;
        return transfer;
    }

    // ----- Transitions d'état -----

    public void approve(String reviewer) {
        transitionTo(TransferStatus.COMPLETED);
        this.reviewedBy = reviewer;
        this.reviewedAt = LocalDateTime.now();
        this.executedAt = this.reviewedAt;
    }

    public void reject(String reviewer, String reason) {
        transitionTo(TransferStatus.REJECTED);
        this.reviewedBy = reviewer;
        this.reviewedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }

    private void transitionTo(TransferStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new BusinessRuleException("TRANSFER_INVALID_STATE",
                    "Transition impossible : " + status + " vers " + next);
        }
        this.status = next;
    }

    /** Vrai si une requête rejouée avec la même clé décrit bien le même virement. */
    public boolean sameRequest(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        return this.fromAccountId.equals(fromAccountId)
                && this.toAccountId.equals(toAccountId)
                && this.amount.compareTo(amount) == 0;
    }

    public String getReference() {
        return "TRF-" + id;
    }

    public Long getId() {
        return id;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public String getFromAccountNumber() {
        return fromAccountNumber;
    }

    public String getToAccountNumber() {
        return toAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getLabel() {
        return label;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }
}
