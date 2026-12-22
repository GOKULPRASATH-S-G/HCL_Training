package com.training.booksapi.dto;

import com.training.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request body for POST and PUT. All fields are required.
 * The client never sends an id; the server assigns it.
 */
@Schema(description = "A book to create or replace. Every field is required.")
public record BookRequest(
        @Schema(description = "Title of the book", example = "Clean Code",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 200)
        @NotBlank(message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String title,

        @Schema(description = "Author name", example = "Robert C. Martin",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 200)
        @NotBlank(message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String author,

        @Schema(description = "ISBN-10 or ISBN-13, checksum included. Hyphens are allowed.",
                example = "978-0-13-235088-4", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "must not be blank")
        @ValidIsbn
        String isbn,

        @Schema(description = "Publication year, from 1 to 2100", example = "2008",
                requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1", maximum = "2100")
        @Positive(message = "must be greater than 0")
        @Max(value = 2100, message = "must be 2100 or earlier")
        int year) {
}
