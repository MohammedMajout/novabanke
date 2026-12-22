package com.novabank.novabank.auth.Dto;

public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {
}
