package com.training.booksapi.service;

import com.training.booksapi.exception.AuthorNotFoundException;
import com.training.booksapi.model.Author;
import com.training.booksapi.repository.AuthorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Author use cases. Authors are stored in MySQL and added automatically when a book is saved under a new name.
 */
@Service
public class AuthorService {

    private static final Sort BY_ID = Sort.by("id");

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Transactional(readOnly = true)
    public List<Author> findAll() {
        return authorRepository.findAll(BY_ID);
    }

    @Transactional(readOnly = true)
    public Author getById(Long id) {
        return authorRepository.findById(id).orElseThrow(() -> new AuthorNotFoundException(id));
    }

    /** Adds the author unless one with this name (ignoring case) already exists. Null or blank names are ignored. */
    @Transactional
    public void ensureExists(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        String trimmed = name.trim();
        if (authorRepository.findByNameIgnoreCase(trimmed).isEmpty()) {
            authorRepository.saveAndFlush(new Author(trimmed));
        }
    }
}
