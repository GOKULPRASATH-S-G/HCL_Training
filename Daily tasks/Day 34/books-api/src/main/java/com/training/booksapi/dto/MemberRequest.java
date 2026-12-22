package com.training.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for create and replace. Validation runs because the controller uses @Valid.
 */
@Schema(description = "A library member to create or replace")
public record MemberRequest(
        @Schema(description = "Full name", example = "Alice Example", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "must not be blank")
        @Size(max = 100, message = "must be at most 100 characters")
        String fullName,

        @Schema(description = "Email address. Stored in lower case, and must be unique.", example = "alice@example.com",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "must not be blank")
        @Email(message = "must be a valid email address")
        @Size(max = 255, message = "must be at most 255 characters")
        String email,

        @Schema(description = "Optional phone number: 7 to 20 digits, may start with +", example = "+91 98765 43210")
        @Pattern(regexp = "^\\+?[0-9 \\-]{7,20}$", message = "must be 7 to 20 digits, optionally starting with +")
        String phone) {
}
