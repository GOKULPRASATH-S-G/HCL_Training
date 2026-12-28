package com.petportal.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.jwt")
@Validated
public record JwtProperties(
        @NotBlank @Size(min = JwtProperties.MIN_SECRET_LENGTH,
                message = JwtProperties.SECRET_LENGTH_MESSAGE) String secret,
        Duration accessTokenTtl,
        Duration refreshTokenTtl) {

    public static final int MIN_SECRET_LENGTH = 32;
    public static final String SECRET_LENGTH_MESSAGE = "app.jwt.secret must be at least 32 characters";
    private static final int DEFAULT_ACCESS_TOKEN_MINUTES = 15;
    private static final int DEFAULT_REFRESH_TOKEN_DAYS = 7;

    public JwtProperties {
        if (secret == null || secret.isBlank() || secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalArgumentException(SECRET_LENGTH_MESSAGE);
        }
        if (accessTokenTtl == null) {
            accessTokenTtl = Duration.ofMinutes(DEFAULT_ACCESS_TOKEN_MINUTES);
        }
        if (refreshTokenTtl == null) {
            refreshTokenTtl = Duration.ofDays(DEFAULT_REFRESH_TOKEN_DAYS);
        }
    }
}
