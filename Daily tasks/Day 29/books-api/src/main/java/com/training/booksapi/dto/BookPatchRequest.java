package com.training.booksapi.dto;

/**
 * Request DTO for PATCH: every field is optional.
 * A null field means "leave this value unchanged".
 */
public record BookPatchRequest(String title, String author, String isbn, Integer year) {
}
