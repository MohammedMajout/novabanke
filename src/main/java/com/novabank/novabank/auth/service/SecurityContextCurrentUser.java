package com.novabank.novabank.auth.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import com.novabank.novabank.shared.security.CurrentUser;
import org.springframework.stereotype.Component;

@Component
public class SecurityContextCurrentUser implements CurrentUser {

    @Override
    public Long userId() {
        Number uid = jwt().getClaim("uid");
        return uid == null ? null : uid.longValue();
    }

    @Override
    public Long customerId() {
        Number cid = jwt().getClaim("cid");
        return cid == null ? null : cid.longValue();
    }

    @Override
    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    private Jwt jwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken token) {
            return token.getToken();
        }
        throw new IllegalStateException("Aucun utilisateur authentifié dans le contexte courant");
    }

}
