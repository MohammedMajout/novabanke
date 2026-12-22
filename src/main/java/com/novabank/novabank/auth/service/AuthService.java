package com.novabank.novabank.auth.service;

import com.novabank.novabank.auth.Dto.LoginRequest;
import com.novabank.novabank.auth.Dto.TokenResponse;
import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.repository.AppUserRepository;
import com.novabank.novabank.shared.audit.AuditContext;
import com.novabank.novabank.shared.audit.AuditEvent;
import com.novabank.novabank.shared.audit.Audited;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository users;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginAttemptService loginAttempts;
    private final ApplicationEventPublisher events;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository users,
                       JwtService jwtService, RefreshTokenService refreshTokenService,
                       LoginAttemptService loginAttempts, ApplicationEventPublisher events) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.loginAttempts = loginAttempts;
        this.events = events;
    }

    public TokenResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException e) {
            // Mauvais mot de passe ou utilisateur inconnu. LockedException et DisabledException ne comptent pas.
            if (loginAttempts.recordFailure(request.username())) {
                events.publishEvent(new AuditEvent("ACCOUNT_LOCKED", request.username(), request.username(),
                        "Verrouillage temporaire après trop d'échecs", true, null, null,
                        AuditContext.currentIp(), LocalDateTime.now()));
            }
            throw e;
        }

        AppUser user = users.findByUsername(request.username()).orElseThrow();
        if (user.getFailedAttempts() > 0 || user.getLockedUntil() != null) {
            loginAttempts.recordSuccess(request.username());
        }
        return tokensFor(user, refreshTokenService.issueForLogin(user.getId()));
    }

    public TokenResponse refresh(String rawRefreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(rawRefreshToken);
        return tokensFor(rotation.user(), rotation.refreshToken());
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeFamilyOf(rawRefreshToken);
    }

    @Audited(action = "LOGOUT_ALL", target = "'user:' + #userId")
    public void logoutAll(Long userId) {
        refreshTokenService.revokeAllForUser(userId);
    }

    private TokenResponse tokensFor(AppUser user, String refreshToken) {
        return new TokenResponse(jwtService.generateToken(user), refreshToken, "Bearer",
                jwtService.expiresInSeconds());
    }



}
