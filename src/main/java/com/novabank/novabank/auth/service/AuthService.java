package com.novabank.novabank.auth.service;

import com.novabank.novabank.auth.Dto.LoginRequest;
import com.novabank.novabank.auth.Dto.TokenResponse;
import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.repository.AppUserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository users;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository users, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        // Lève une AuthenticationException si l'identifiant, le mot de passe ou le statut sont invalides
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        AppUser user = users.findByUsername(request.username()).orElseThrow();
        return new TokenResponse(jwtService.generateToken(user), "Bearer", jwtService.expiresInSeconds());
    }



}
