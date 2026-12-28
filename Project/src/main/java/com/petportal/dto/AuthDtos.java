package com.petportal.dto;

import com.petportal.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    @Schema(description = "Request payload to register a new adopter account")
    public record RegisterRequest(
            @Schema(description = "Unique account email address", example = "asha@example.com")
            @NotBlank @Email @Size(max = 160) String email,
            @Schema(description = "Account password: 8 to 72 characters with at least one letter and one digit",
                    example = "SecretPass1")
            @NotBlank
            @Size(min = 8, max = 72)
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$",
                    message = "Password must contain at least one letter and one digit")
            String password,
            @Schema(description = "Full name of the adopter", example = "Asha Raman")
            @NotBlank @Size(max = 120) String fullName,
            @Schema(description = "Optional contact phone number", example = "+91 98765 43210")
            @Size(max = 30) String phone) {
    }

    @Schema(description = "Credentials for logging in")
    public record LoginRequest(
            @Schema(description = "Registered account email address", example = "asha@example.com")
            @NotBlank @Email @Size(max = 160) String email,
            @Schema(description = "Account password (8 to 72 characters, at least one letter and one digit)",
                    example = "SecretPass1")
            @NotBlank @Size(max = 72) String password) {
    }

    @Schema(description = "Opaque refresh token rotation payload")
    public record RefreshRequest(
            @Schema(description = "Opaque Base64URL refresh token issued during login or a prior refresh",
                    example = "dGhpc19pc19hbl9vcGFxdWVfcmVmcmVzaF90b2tlbl9leGFtcGxl")
            @NotBlank @Size(max = 512) String refreshToken) {
    }

    @Schema(description = "Refresh token revocation payload for logout")
    public record LogoutRequest(
            @Schema(description = "Opaque Base64URL refresh token to revoke",
                    example = "dGhpc19pc19hbl9vcGFxdWVfcmVmcmVzaF90b2tlbl9leGFtcGxl")
            @NotBlank @Size(max = 512) String refreshToken) {
    }

    @Schema(description = "Issued JWT access token and rotated opaque refresh token")
    public record TokenResponse(
            @Schema(description = "Signed JWT Bearer access token", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.signature")
            String accessToken,
            @Schema(description = "Opaque Base64URL refresh token for obtaining new access tokens",
                    example = "dGhpc19pc19hbl9vcGFxdWVfcmVmcmVzaF90b2tlbl9leGFtcGxl")
            String refreshToken,
            @Schema(description = "Authorization header token scheme", example = "Bearer")
            String tokenType,
            @Schema(description = "Access token lifetime in seconds", example = "900")
            long expiresIn) {
    }

    @Schema(description = "Authenticated user profile (never exposes password hashes)")
    public record UserResponse(
            @Schema(description = "Unique user identifier", example = "1") Long id,
            @Schema(description = "User email address", example = "asha@example.com") String email,
            @Schema(description = "User full name", example = "Asha Raman") String fullName,
            @Schema(description = "Assigned portal role", example = "ADOPTER") Role role) {
    }
}
