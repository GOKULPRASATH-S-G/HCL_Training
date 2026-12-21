package com.training.booksapi.service;

import com.training.booksapi.exception.AuthorNotFoundException;
import com.training.booksapi.model.Author;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory storage for authors. An author is added automatically the first time
 * a book is saved under that name.
 */
@Service
public class AuthorService {

    private final Map<Long, Author> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public AuthorService() {
        save("Robert C. Martin");
        save("Joshua Bloch");
        save("Kathy Sierra");
    }

    public List<Author> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Author::getId))
                .toList();
    }

    public Author getById(Long id) {
        Author author = store.get(id);
        if (author == null) {
            throw new AuthorNotFoundException(id);
        }
        return author;
    }

    /** Adds the author if no author with this name (ignoring case) exists yet. Null or blank names are ignored. */
    public synchronized void ensureExists(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        boolean exists = store.values().stream()
                .anyMatch(a -> a.getName().equalsIgnoreCase(name.trim()));
        if (!exists) {
            save(name.trim());
        }
    }

    private Author save(String name) {
        Author author = new Author(sequence.incrementAndGet(), name);
        store.put(author.getId(), author);
        return author;
    }
}
