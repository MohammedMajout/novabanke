package com.novabank.novabank.auth.entity;


import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "REFRESH_TOKEN")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "TOKEN_HASH", nullable = false, unique = true, updatable = false, length = 64)
    private String tokenHash;

    @Column(name = "USER_ID", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "FAMILY_ID", nullable = false, updatable = false, length = 36)
    private String familyId;

    @Column(name = "EXPIRES_AT", nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "REVOKED_AT")
    private LocalDateTime revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "REVOKED_REASON", length = 20)
    private RevocationReason revokedReason;

    protected RefreshToken() {
        // exigé par JPA
    }

    public RefreshToken(String tokenHash, Long userId, String familyId, LocalDateTime expiresAt) {
        this.tokenHash = tokenHash;
        this.userId = userId;
        this.familyId = familyId;
        this.expiresAt = expiresAt;
        this.createdAt = LocalDateTime.now();
    }

    public void revoke(RevocationReason reason, LocalDateTime now) {
        this.revokedAt = now;
        this.revokedReason = reason;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(LocalDateTime now) {
        return !expiresAt.isAfter(now);
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFamilyId() {
        return familyId;
    }

    public RevocationReason getRevokedReason() {
        return revokedReason;
    }

}
