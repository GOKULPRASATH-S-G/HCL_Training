package com.training.booksapi.mapper;

import com.training.booksapi.dto.BookPatchRequest;
import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.model.Book;
import org.springframework.stereotype.Component;

/**
 * Mapping layer: converts between DTOs (API shape) and the Book entity (internal shape).
 */
@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return new Book(null, request.title(), request.author(), request.isbn(), request.year());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getYear());
    }

    /** Partial update: copy each non-null field from the patch; keep the existing value for null fields. */
    public Book applyPatch(Book existing, BookPatchRequest patch) {
        return new Book(
                existing.getId(),
                patch.title() != null ? patch.title() : existing.getTitle(),
                patch.author() != null ? patch.author() : existing.getAuthor(),
                patch.isbn() != null ? patch.isbn() : existing.getIsbn(),
                patch.year() != null ? patch.year() : existing.getYear());
    }
}
