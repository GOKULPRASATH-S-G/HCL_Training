package com.training.booksapi.dto;

import com.training.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for PATCH. Every field is optional: null means "leave unchanged".
 * A field that IS sent must still be valid, so a blank string is rejected.
 * (@Pattern accepts null, which is what makes these fields optional.)
 */
public record BookPatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String title,

        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String author,

        @ValidIsbn
        String isbn,

        @Positive(message = "must be greater than 0")
        @Max(value = 2100, message = "must be 2100 or earlier")
        Integer year) {
}
