package com.training.booksapi.repository;

import com.training.booksapi.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    /** Derived query: WHERE LOWER(name) = LOWER(?) */
    Optional<Author> findByNameIgnoreCase(String name);
}
