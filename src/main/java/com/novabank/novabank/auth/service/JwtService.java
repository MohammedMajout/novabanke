package com.novabank.novabank.auth.service;


import com.novabank.novabank.auth.Config.JwtProperties;
import com.novabank.novabank.auth.entity.AppUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final JwtProperties properties;

    public JwtService(JwtEncoder encoder, JwtProperties properties) {
        this.encoder = encoder;
        this.properties = properties;
    }
    public String generateToken(AppUser user) {
        Instant now = Instant.now();
        List<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .toList();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .issuedAt(now)
                .expiresAt(now.plus(properties.expirationMinutes(), ChronoUnit.MINUTES))
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("roles", roleNames);

        if (user.getCustomerId() != null) {
            claims.claim("cid", user.getCustomerId());
        }

        // L'en-tête doit préciser HS256, sinon Nimbus cherche une clé RSA et échoue
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    public long expiresInSeconds() {
        return properties.expirationMinutes() * 60;
    }
}
