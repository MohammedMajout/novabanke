package com.novabank.novabank.auth.Dto;

public record TokenResponse(String accessToken, String tokenType,long expiresIn) {
}
