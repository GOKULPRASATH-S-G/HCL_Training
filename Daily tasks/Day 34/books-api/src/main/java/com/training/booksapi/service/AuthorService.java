package com.training.booksapi.service;

import com.training.booksapi.exception.AuthorNotFoundException;
import com.training.booksapi.model.Author;
import com.training.booksapi.repository.AuthorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    /**
     * Returns the stored author with this name (ignoring case), creating it if it does not exist yet.
     */
    @Transactional
    public Author findOrCreate(String name) {
        String trimmed = name.trim();
        return authorRepository.findByNameIgnoreCase(trimmed)
                .orElseGet(() -> authorRepository.saveAndFlush(new Author(trimmed)));
    }
}
