package com.novabank.novabank.auth.service;


import com.novabank.novabank.auth.repository.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class RefreshTokenCleanupJob {
    private static final Logger log = LoggerFactory.getLogger(RefreshTokenCleanupJob.class);

    private final RefreshTokenRepository tokens;

    public RefreshTokenCleanupJob(RefreshTokenRepository tokens) {
        this.tokens = tokens;
    }

    // Tous les jours à 03:00 (secondes, minutes, heures, jour, mois, jour de semaine)
    @Scheduled(cron = "0 0 3 * * *", zone = "Africa/Casablanca")
    @Transactional
    public void purgeExpiredTokens() {
        // On ne supprime que les jetons expirés : un jeton révoqué mais non expiré sert à détecter la réutilisation
        int deleted = tokens.deleteExpiredBefore(LocalDateTime.now());
        log.info("Nettoyage des refresh tokens : {} supprimés", deleted);
    }

}
