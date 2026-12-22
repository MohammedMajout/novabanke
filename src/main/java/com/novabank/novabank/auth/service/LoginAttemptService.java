package com.novabank.novabank.auth.service;

import com.novabank.novabank.auth.Config.LockoutProperties;
import com.novabank.novabank.auth.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LoginAttemptService {

    private final AppUserRepository users;
    private final LockoutProperties properties;

    public LoginAttemptService(AppUserRepository users, LockoutProperties properties) {
        this.users = users;
        this.properties = properties;
    }

    /**
     * REQUIRES_NEW : le comptage doit survivre même si la transaction appelante est annulée.
     * @return true si CETTE tentative vient de verrouiller le compte
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean recordFailure(String username) {
        return users.findByUsernameForUpdate(username).map(user -> {
            LocalDateTime now = LocalDateTime.now();
            if (user.isTemporarilyLocked(now)) {
                return false;   // verrouillé entre-temps par une tentative simultanée
            }
            user.registerFailedLogin(now, properties.maxAttempts(), properties.durationMinutes());
            return user.isTemporarilyLocked(now);
        }).orElse(false);       // nom inconnu : rien à compter, et rien à révéler
    }

    @Transactional
    public void recordSuccess(String username) {
        users.findByUsernameForUpdate(username).ifPresent(user -> user.registerSuccessfulLogin());
    }
}
