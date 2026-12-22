package com.training.booksapi.mapper;

import com.training.booksapi.dto.BookPatchRequest;
import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.model.Author;
import com.training.booksapi.model.Book;
import org.springframework.stereotype.Component;

/**
 * Mapping layer: converts between DTOs (API shape) and the Book entity (database shape).
 *
 * The Book built from a request holds the author's NAME in a new Author object. The service
 * turns that name into the stored author (finding it, or creating it).
 */
@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return new Book(null, request.title(), new Author(request.author()),
                normalizeIsbn(request.isbn()), request.year());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor().getName(),
                book.getIsbn(), book.getYear(), book.isBorrowed());
    }

    /** Partial update: copies each non-null field from the patch and keeps the rest. Returns a new object. */
    public Book applyPatch(Book existing, BookPatchRequest patch) {
        return new Book(
                existing.getId(),
                patch.title() != null ? patch.title() : existing.getTitle(),
                patch.author() != null ? new Author(patch.author()) : existing.getAuthor(),
                patch.isbn() != null ? normalizeIsbn(patch.isbn()) : existing.getIsbn(),
                patch.year() != null ? patch.year() : existing.getYear());
    }

    /** Stores ISBNs without hyphens or spaces, so the unique constraint catches duplicates. */
    static String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }
}
