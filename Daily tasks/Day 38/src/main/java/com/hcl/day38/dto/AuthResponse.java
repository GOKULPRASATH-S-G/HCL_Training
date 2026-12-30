package com.hcl.day38.dto;

public record AuthResponse(String tokenType, String accessToken, String refreshToken,
                           long accessTokenExpiresInSeconds) {}
