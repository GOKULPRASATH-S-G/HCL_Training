package com.training.booksapi.mapper;

import com.training.booksapi.dto.BookPatchRequest;
import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.model.Book;
import org.springframework.stereotype.Component;

/**
 * Mapping layer: converts between DTOs (API shape) and the Book entity (database shape).
 */
@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return new Book(null, request.title(), request.author(), normalizeIsbn(request.isbn()), request.year());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getYear());
    }

    /** Partial update: copies each non-null field from the patch and keeps the rest. Returns a new object. */
    public Book applyPatch(Book existing, BookPatchRequest patch) {
        return new Book(
                existing.getId(),
                patch.title() != null ? patch.title() : existing.getTitle(),
                patch.author() != null ? patch.author() : existing.getAuthor(),
                patch.isbn() != null ? normalizeIsbn(patch.isbn()) : existing.getIsbn(),
                patch.year() != null ? patch.year() : existing.getYear());
    }

    /**
     * Stores ISBNs without hyphens or spaces, so "978-0-13-235088-4" and "9780132350884"
     * are the same ISBN and the unique constraint catches the duplicate.
     */
    static String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }
}
