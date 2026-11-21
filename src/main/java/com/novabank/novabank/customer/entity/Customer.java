package com.novabank.novabank.customer.entity;

import com.novabank.novabank.shared.entity.AuditableEntity;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "CUSTOMER")
public class Customer extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Simple identifiant, pas de @OneToOne vers AppUser : le module customer ne dépend pas du module auth
    @Column(name = "USER_ID", nullable = false, unique = true, updatable = false)
    private Long userId;

    @Column(name = "FIRST_NAME", nullable = false, length = 80)
    private String firstName;

    @Column(name = "LAST_NAME", nullable = false, length = 80)
    private String lastName;

    @Column(name = "BIRTH_DATE", nullable = false)
    private LocalDate birthDate;

    @Column(name = "NATIONAL_ID", nullable = false, unique = true, length = 20)
    private String nationalId;

    @Column(name = "PHONE", nullable = false, length = 20)
    private String phone;

    @Embedded
    private Address address;

    @Enumerated(EnumType.STRING)
    @Column(name = "KYC_STATUS", nullable = false, length = 20)
    private KycStatus kycStatus = KycStatus.PENDING;

    @Column(name = "KYC_REJECTION_REASON", length = 500)
    private String kycRejectionReason;

    @Column(name = "KYC_REVIEWED_BY", length = 100)
    private String kycReviewedBy;

    @Column(name = "KYC_REVIEWED_AT")
    private LocalDateTime kycReviewedAt;

    protected Customer() {
        // exigé par JPA
    }

    public Customer(Long userId, String firstName, String lastName, LocalDate birthDate,
                    String nationalId, String phone, Address address) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.nationalId = nationalId;
        this.phone = phone;
        this.address = address;
    }

    public void approve(String reviewer){
        requirePending();
        this.kycStatus = KycStatus.APPROVED;
        this.kycReviewedBy = reviewer;
        this.kycReviewedAt = LocalDateTime.now();
        this.kycRejectionReason = null;
    }
    public void reject(String reviewer, String reason) {
        requirePending();
        this.kycStatus = KycStatus.REJECTED;
        this.kycReviewedBy = reviewer;
        this.kycReviewedAt = LocalDateTime.now();
        this.kycRejectionReason = reason;
    }
    public void updateContact(String phone, Address address) {
        this.phone = phone;
        this.address = address;
        // Corriger son dossier après un rejet le remet en attente de validation
        if (this.kycStatus == KycStatus.REJECTED) {
            this.kycStatus = KycStatus.PENDING;
            this.kycRejectionReason = null;
            this.kycReviewedBy = null;
            this.kycReviewedAt = null;
        }
    }


    private void requirePending(){
        if (this.kycStatus != kycStatus.PENDING){
            throw new BusinessRuleException("KYC_INVALID8STATE" ,  "Le dossier KYC n'est pas en attente (statut actuel : " + this.kycStatus + ")");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getPhone() {
        return phone;
    }

    public Address getAddress() {
        return address;
    }

    public KycStatus getKycStatus() {
        return kycStatus;
    }

    public String getKycRejectionReason() {
        return kycRejectionReason;
    }

    public String getKycReviewedBy() {
        return kycReviewedBy;
    }

    public LocalDateTime getKycReviewedAt() {
        return kycReviewedAt;
    }


}
