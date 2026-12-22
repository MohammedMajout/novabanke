package com.novabank.novabank.auth.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "novabank.security.lockout")
public record LockoutProperties(int maxAttempts,long durationMinutes) {
}
