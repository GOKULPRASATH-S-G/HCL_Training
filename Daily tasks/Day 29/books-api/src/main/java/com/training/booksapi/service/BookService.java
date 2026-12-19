package com.training.booksapi.service;

import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.model.Book;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory storage for books. Data lives only as long as the application runs.
 * Replaced by JPA repositories on Day 32.
 */
@Service
public class BookService {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public BookService() {
        create(new Book(null, "Clean Code", "Robert C. Martin", "9780132350884", 2008));
        create(new Book(null, "Effective Java", "Joshua Bloch", "9780134685991", 2018));
        create(new Book(null, "Head First Java", "Kathy Sierra", "9780596009205", 2005));
    }

    /**
     * Search. Every parameter is optional; null means "do not filter on this".
     * Title and author match case-insensitively as a substring. All filters combine with AND.
     */
    public List<Book> findAll(String title, String author, Integer year) {
        return store.values().stream()
                .filter(b -> containsIgnoreCase(b.getTitle(), title))
                .filter(b -> containsIgnoreCase(b.getAuthor(), author))
                .filter(b -> year == null || b.getYear() == year)
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    /** All books by exactly this author name (ignoring case). Used by the nested /authors/{id}/books route. */
    public List<Book> findByAuthorName(String authorName) {
        return store.values().stream()
                .filter(b -> authorName.equalsIgnoreCase(b.getAuthor()))
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Book getById(Long id) {
        Book book = store.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    public Book create(Book newBook) {
        Book saved = newBook.withId(sequence.incrementAndGet());
        store.put(saved.getId(), saved);
        return saved;
    }

    /** Full replacement (PUT): every field is overwritten, the id stays the same. */
    public Book update(Long id, Book replacement) {
        if (!store.containsKey(id)) {
            throw new BookNotFoundException(id);
        }
        Book updated = replacement.withId(id);
        store.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }

    /** Null filter means no filter; a null field never matches a non-null filter. */
    private static boolean containsIgnoreCase(String field, String term) {
        if (term == null) {
            return true;
        }
        return field != null && field.toLowerCase().contains(term.toLowerCase());
    }
}
