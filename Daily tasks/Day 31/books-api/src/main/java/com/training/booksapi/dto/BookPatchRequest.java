package com.training.booksapi.dto;

import com.training.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request body for PATCH. Every field is optional: a missing field keeps its current value.
 * A field that IS sent must still be valid, so a blank string is rejected.
 */
@Schema(description = "Fields to change. Send only the fields you want to update; all are optional.")
public record BookPatchRequest(
        @Schema(description = "New title (optional)", example = "The Pragmatic Programmer", maxLength = 200)
        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String title,

        @Schema(description = "New author name (optional)", example = "David Thomas", maxLength = 200)
        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String author,

        @Schema(description = "New ISBN-10 or ISBN-13 (optional)", example = "9780135957059")
        @ValidIsbn
        String isbn,

        @Schema(description = "New publication year (optional), from 1 to 2100", example = "2024",
                minimum = "1", maximum = "2100")
        @Positive(message = "must be greater than 0")
        @Max(value = 2100, message = "must be 2100 or earlier")
        Integer year) {
}
