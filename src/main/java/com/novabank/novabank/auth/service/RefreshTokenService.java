package com.novabank.novabank.auth.service;

import com.novabank.novabank.auth.Config.JwtProperties;
import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.entity.RefreshToken;
import com.novabank.novabank.auth.entity.RevocationReason;
import com.novabank.novabank.auth.repository.AppUserRepository;
import com.novabank.novabank.auth.repository.RefreshTokenRepository;
import com.novabank.novabank.shared.audit.AuditContext;
import com.novabank.novabank.shared.audit.AuditEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {
    public record Rotation(AppUser user, String refreshToken) {
    }

    private final RefreshTokenRepository tokens;
    private final AppUserRepository users;
    private final JwtProperties properties;
    private final ApplicationEventPublisher events;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository tokens, AppUserRepository users,
                               JwtProperties properties, ApplicationEventPublisher events) {
        this.tokens = tokens;
        this.users = users;
        this.properties = properties;
        this.events = events;
    }

    /** Nouvelle connexion : nouvelle famille de jetons. */
    @Transactional
    public String issueForLogin(Long userId) {
        return create(userId, UUID.randomUUID().toString());
    }

    /**
     * noRollbackFor : quand on détecte un vol, on révoque la famille PUIS on lève une exception.
     * Sans cet attribut, l'exception annulerait la révocation.
     */
    @Transactional(noRollbackFor = AuthenticationException.class)
    public Rotation rotate(String rawToken) {
        LocalDateTime now = LocalDateTime.now();
        RefreshToken current = tokens.findByTokenHashForUpdate(hash(rawToken))
                .orElseThrow(() -> new BadCredentialsException("Refresh token inconnu"));

        if (current.isRevoked()) {
            if (current.getRevokedReason() == RevocationReason.ROTATED) {
                // Un jeton DÉJÀ remplacé revient : quelqu'un a copié un ancien jeton. On coupe toute la famille.
                Long userId = current.getUserId();
                String familyId = current.getFamilyId();
                tokens.revokeFamily(familyId, now, RevocationReason.REUSE_DETECTED);
                publishReuseAlert(userId, familyId);
                throw new BadCredentialsException("Réutilisation d'un refresh token détectée");
            }
            throw new BadCredentialsException("Refresh token révoqué");
        }
        if (current.isExpired(now)) {
            throw new BadCredentialsException("Refresh token expiré");
        }

        AppUser user = users.findWithRolesById(current.getUserId())
                .orElseThrow(() -> new BadCredentialsException("Utilisateur introuvable"));
        if (!user.canAuthenticate(now)) {
            tokens.revokeFamily(current.getFamilyId(), now, RevocationReason.USER_INACTIVE);
            throw new BadCredentialsException("Compte inactif ou verrouillé");
        }

        // Rotation : l'ancien jeton est consommé, un nouveau le remplace dans la même famille
        current.revoke(RevocationReason.ROTATED, now);
        String newRawToken = create(user.getId(), current.getFamilyId());
        return new Rotation(user, newRawToken);
    }

    /** Déconnexion : coupe toute la chaîne de jetons de cette connexion. Silencieux si le jeton est inconnu. */
    @Transactional
    public void revokeFamilyOf(String rawToken) {
        tokens.findByTokenHash(hash(rawToken)).ifPresent(token ->
                tokens.revokeFamily(token.getFamilyId(), LocalDateTime.now(), RevocationReason.LOGOUT));
    }

    /** Déconnexion de tous les appareils. */
    @Transactional
    public void revokeAllForUser(Long userId) {
        tokens.revokeAllForUser(userId, LocalDateTime.now(), RevocationReason.LOGOUT_ALL);
    }

    private String create(Long userId, String familyId) {
        byte[] bytes = new byte[32];                       // 256 bits d'aléa
        random.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        LocalDateTime expiresAt = LocalDateTime.now().plusDays(properties.refreshExpirationDays());
        tokens.save(new RefreshToken(hash(rawToken), userId, familyId, expiresAt));
        return rawToken;                                   // la valeur brute n'est JAMAIS stockée
    }

    private void publishReuseAlert(Long userId, String familyId) {
        String username = users.findById(userId).map(AppUser::getUsername).orElse("unknown");
        events.publishEvent(new AuditEvent("REFRESH_TOKEN_REUSE", username, "family:" + familyId, null,
                false, "BadCredentialsException", "Réutilisation d'un refresh token détectée",
                AuditContext.currentIp(), LocalDateTime.now()));
    }

    static String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
