package com.petportal.dto;

import com.petportal.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class UserDtos {

    private UserDtos() {
    }

    public record CreateUserRequest(
            @Schema(example = "newstaff@petportal.local") @NotBlank @Email @Size(max = 160) String email,
            @Schema(example = "Kiran Patel") @NotBlank @Size(max = 120) String fullName,
            @Schema(example = "SHELTER_STAFF") @NotNull Role role,
            @Schema(example = "1") Long vetId,
            @Schema(example = "1") Long shelterId) {
    }

    public record UpdateUserRequest(
            @Schema(example = "newstaff@petportal.local") @NotBlank @Email @Size(max = 160) String email,
            @Schema(example = "Kiran Patel") @NotBlank @Size(max = 120) String fullName,
            @Schema(example = "SHELTER_STAFF") @NotNull Role role,
            @Schema(example = "1") Long vetId,
            @Schema(example = "1") Long shelterId) {
    }

    public record PatchUserRequest(
            @Schema(example = "updated@petportal.local")
            @Email
            @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
            @Size(max = 160) String email,
            @Schema(example = "Kiran Patel")
            @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
            @Size(max = 120) String fullName,
            @Schema(example = "ADMIN") Role role,
            @Schema(example = "1") Long vetId,
            @Schema(example = "1") Long shelterId) {
    }

    public record UserResponse(
            Long id,
            String email,
            String fullName,
            Role role,
            Long vetId,
            Long shelterId) {
    }
}
