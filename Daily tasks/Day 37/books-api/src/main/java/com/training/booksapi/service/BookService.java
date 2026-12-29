package com.training.booksapi.service;

import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.entity.Book;
import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.repository.BookRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private static final int PUBLIC_PREVIEW_LIMIT = 3;

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getPublicBooks() {
        return bookRepository.findAll().stream()
                .limit(PUBLIC_PREVIEW_LIMIT)
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = findOrThrow(id);
        return toResponse(book);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponse createBook(BookRequest request) {
        Book book = new Book(
                request.title().trim(),
                request.author().trim(),
                request.description() == null ? null : request.description().trim());
        return toResponse(bookRepository.save(book));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findOrThrow(id);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setDescription(request.description() == null ? null : request.description().trim());
        return toResponse(bookRepository.save(book));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteBook(Long id) {
        Book book = findOrThrow(id);
        bookRepository.delete(book);
    }

    private Book findOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getDescription());
    }
}
