package com.novabank.novabank.audit.service;

import com.novabank.novabank.shared.audit.AuditContext;
import com.novabank.novabank.shared.audit.AuditEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SecurityAuditListener {
    private final ApplicationEventPublisher events;

    public SecurityAuditListener(ApplicationEventPublisher events) {
        this.events = events;
    }

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        if (!isPasswordLogin(event.getAuthentication())) {
            return;
        }
        events.publishEvent(new AuditEvent("LOGIN_SUCCESS", event.getAuthentication().getName(),
                null, null, true, null, null, AuditContext.currentIp(), LocalDateTime.now()));
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        if (!isPasswordLogin(event.getAuthentication())) {
            return;
        }
        events.publishEvent(new AuditEvent("LOGIN_FAILURE", event.getAuthentication().getName(),
                null, null, false, event.getException().getClass().getSimpleName(),
                "Authentification refusée", AuditContext.currentIp(), LocalDateTime.now()));
    }

    // On ne trace que les connexions par mot de passe (pas la vérification d'un jeton à chaque requête)
    private boolean isPasswordLogin(Authentication authentication) {
        return authentication instanceof UsernamePasswordAuthenticationToken;
    }
}
