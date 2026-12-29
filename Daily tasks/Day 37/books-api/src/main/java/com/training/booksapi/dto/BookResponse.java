package com.training.booksapi.dto;

public record BookResponse(
        Long id,
        String title,
        String author,
        String description) {
}
