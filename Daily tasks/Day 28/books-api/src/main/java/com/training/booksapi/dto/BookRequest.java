package com.training.booksapi.dto;

/**
 * Request DTO: the body a client sends for POST and PUT.
 * The client never sends an id; the server assigns it.
 */
public record BookRequest(String title, String author, String isbn, int year) {
}
