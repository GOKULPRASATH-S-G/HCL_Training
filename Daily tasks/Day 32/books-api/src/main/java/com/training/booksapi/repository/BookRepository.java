package com.training.booksapi.repository;

import com.training.booksapi.model.Book;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Data access for books. Spring Data writes the implementation; no SQL is needed for the basic methods.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Derived query: Spring builds the SQL from the method name.
     * Finds books whose author CONTAINS the text, ignoring case.
     * Generated SQL is roughly: WHERE LOWER(author) LIKE LOWER('%text%')
     */
    List<Book> findByAuthorContainingIgnoreCase(String author, Sort sort);

    /**
     * Explicit JPQL with @Query: the author name must match exactly, ignoring case.
     * Used by the nested route /api/v1/authors/{id}/books.
     */
    @Query("SELECT b FROM Book b WHERE LOWER(b.author) = LOWER(:author) ORDER BY b.id")
    List<Book> findAllByAuthorExact(@Param("author") String author);
}
