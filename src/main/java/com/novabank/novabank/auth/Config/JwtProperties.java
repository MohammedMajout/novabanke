package com.novabank.novabank.auth.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "novabank.security.jwt")
public record JwtProperties (
    String secret, long expirationMinutes, long refreshExpirationDays, String issuer
)

{
}
