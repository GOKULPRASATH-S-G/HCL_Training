package com.training.booksapi.dto;

import com.training.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for POST and PUT. All fields are required.
 * The client never sends an id; the server assigns it.
 */
public record BookRequest(
        @NotBlank(message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String title,

        @NotBlank(message = "must not be blank")
        @Size(max = 200, message = "must be at most 200 characters")
        String author,

        @NotBlank(message = "must not be blank")
        @ValidIsbn
        String isbn,

        @Positive(message = "must be greater than 0")
        @Max(value = 2100, message = "must be 2100 or earlier")
        int year) {
}
