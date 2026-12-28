package com.petportal.dto;

import com.petportal.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class UserDtos {

    private UserDtos() {
    }

    @Schema(description = "Admin request payload to create a portal user")
    public record CreateUserRequest(
            @Schema(description = "Unique user email address", example = "newstaff@petportal.local")
            @NotBlank @Email @Size(max = 160) String email,
            @Schema(description = "User full name", example = "Kiran Patel")
            @NotBlank @Size(max = 120) String fullName,
            @Schema(description = "Assigned portal role", example = "SHELTER_STAFF")
            @NotNull Role role,
            @Schema(description = "Optional linked veterinarian ID (positive)", example = "1") @Positive Long vetId,
            @Schema(description = "Optional linked shelter ID (positive)", example = "1") @Positive Long shelterId) {
    }

    @Schema(description = "Admin request payload for full user replacement")
    public record UpdateUserRequest(
            @Schema(description = "Unique user email address", example = "newstaff@petportal.local")
            @NotBlank @Email @Size(max = 160) String email,
            @Schema(description = "User full name", example = "Kiran Patel")
            @NotBlank @Size(max = 120) String fullName,
            @Schema(description = "Assigned portal role", example = "SHELTER_STAFF")
            @NotNull Role role,
            @Schema(description = "Optional linked veterinarian ID (positive)", example = "1") @Positive Long vetId,
            @Schema(description = "Optional linked shelter ID (positive)", example = "1") @Positive Long shelterId) {
    }

    @Schema(description = "Admin partial update payload; null fields are left unchanged")
    public record PatchUserRequest(
            @Schema(description = "Updated email address", example = "updated@petportal.local")
            @Email
            @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
            @Size(max = 160) String email,
            @Schema(description = "Updated full name", example = "Kiran Patel")
            @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
            @Size(max = 120) String fullName,
            @Schema(description = "Updated portal role", example = "ADMIN") Role role,
            @Schema(description = "Optional linked veterinarian ID (positive)", example = "1") @Positive Long vetId,
            @Schema(description = "Optional linked shelter ID (positive)", example = "1") @Positive Long shelterId) {
    }

    @Schema(description = "Admin view of a portal user (never exposes password hashes)")
    public record UserResponse(
            @Schema(description = "Unique user identifier", example = "1") Long id,
            @Schema(description = "User email address", example = "staff@petportal.local") String email,
            @Schema(description = "User full name", example = "Kiran Patel") String fullName,
            @Schema(description = "Assigned portal role", example = "SHELTER_STAFF") Role role,
            @Schema(description = "Linked veterinarian ID, if applicable", example = "1") Long vetId,
            @Schema(description = "Linked shelter ID, if applicable", example = "1") Long shelterId) {
    }
}
