package com.training.booksapi.dto;

/**
 * Response DTO: the body the API returns for a book.
 */
public record BookResponse(Long id, String title, String author, String isbn, int year) {
}
