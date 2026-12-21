package com.training.booksapi.service;

import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.model.Book;
import com.training.booksapi.repository.BookRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Book use cases. Data is stored in MySQL through BookRepository.
 */
@Service
public class BookService {

    private static final Sort BY_ID = Sort.by("id");

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Search. Null parameters are not filtered on. Title and author match case-insensitively as part of the text.
     * The author filter runs in the database (derived query). Title and year are then filtered in memory,
     * which is fine at this size. Larger data would move them into the query too.
     */
    @Transactional(readOnly = true)
    public List<Book> findAll(String title, String author, Integer year) {
        List<Book> candidates = author != null
                ? bookRepository.findByAuthorContainingIgnoreCase(author, BY_ID)
                : bookRepository.findAll(BY_ID);
        return candidates.stream()
                .filter(b -> containsIgnoreCase(b.getTitle(), title))
                .filter(b -> year == null || b.getYear() == year)
                .toList();
    }

    /** Exact author name, ignoring case. Used by the nested route. */
    @Transactional(readOnly = true)
    public List<Book> findByAuthorName(String authorName) {
        return bookRepository.findAllByAuthorExact(authorName);
    }

    @Transactional(readOnly = true)
    public Book getById(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    public Book create(Book newBook) {
        newBook.setId(null);
        return bookRepository.saveAndFlush(newBook);
    }

    /** Full replacement: copies every field onto the stored row. The id stays the same. */
    @Transactional
    public Book update(Long id, Book replacement) {
        Book existing = getById(id);
        existing.setTitle(replacement.getTitle());
        existing.setAuthor(replacement.getAuthor());
        existing.setIsbn(replacement.getIsbn());
        existing.setYear(replacement.getYear());
        return bookRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    /** Null filter means no filter. */
    private static boolean containsIgnoreCase(String field, String term) {
        if (term == null) {
            return true;
        }
        return field != null && field.toLowerCase().contains(term.toLowerCase());
    }
}
