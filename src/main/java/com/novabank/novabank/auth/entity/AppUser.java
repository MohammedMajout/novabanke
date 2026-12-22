package com.novabank.novabank.auth.entity;

import jakarta.persistence.*;
import com.novabank.novabank.shared.entity.AuditableEntity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "APP_USER")
public class AppUser extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "USERNAME", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "PASSWORD_HASH", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "CUSTOMER_ID")
    private Long customerId;

    @Column(name = "FAILED_ATTEMPTS", nullable = false)
    private int failedAttempts = 0;

    @Column(name = "LOCKED_UNTIL")
    private LocalDateTime lockedUntil;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "APP_USER_ROLE",
            joinColumns = @JoinColumn(name = "USER_ID"),
            inverseJoinColumns = @JoinColumn(name = "ROLE_ID"))
    private Set<Role> roles = new HashSet<>();

    protected AppUser() {
    }

    public AppUser(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }
    public void linkCustomer(Long customerId) {
        this.customerId = customerId;
    }
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    // ----- Verrouillage après échecs de connexion -----

    public void registerFailedLogin(LocalDateTime now, int maxAttempts, long lockMinutes) {
        // Un ancien verrou expiré : on repart de zéro
        if (lockedUntil != null && !lockedUntil.isAfter(now)) {
            failedAttempts = 0;
            lockedUntil = null;
        }
        failedAttempts++;
        if (failedAttempts >= maxAttempts) {
            lockedUntil = now.plusMinutes(lockMinutes);
        }
    }

    public void registerSuccessfulLogin() {
        failedAttempts = 0;
        lockedUntil = null;
    }

    /** Déverrouillage manuel par un administrateur. Ne réactive pas un compte désactivé. */
    public void unlock() {
        if (status == UserStatus.LOCKED) {
            status = UserStatus.ACTIVE;
        }
        failedAttempts = 0;
        lockedUntil = null;
    }

    public boolean isTemporarilyLocked(LocalDateTime now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    public boolean canAuthenticate(LocalDateTime now) {
        return status == UserStatus.ACTIVE && !isTemporarilyLocked(now);
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }
}
