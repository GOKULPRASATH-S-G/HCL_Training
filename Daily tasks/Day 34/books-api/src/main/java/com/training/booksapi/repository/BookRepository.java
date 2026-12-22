package com.training.booksapi.repository;

import com.training.booksapi.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    /**
     * The main list. Returns one page of books, filtered by the specification.
     *
     * @EntityGraph loads each book's author in the same SQL query (a LEFT JOIN).
     * Without it, Hibernate runs one extra query per distinct author while mapping the page:
     * that is the N+1 problem. See docs/n-plus-one-and-rollback.md for how to see it.
     */
    @Override
    @EntityGraph(attributePaths = "author")
    Page<Book> findAll(Specification<Book> spec, Pageable pageable);

    /**
     * The nested route /api/v1/authors/{id}/books.
     * JOIN FETCH is the explicit form of the same fix: the author comes with the books in one query.
     */
    @Query("SELECT b FROM Book b JOIN FETCH b.author a WHERE a.id = :authorId ORDER BY b.id")
    List<Book> findAllByAuthorIdWithAuthor(@Param("authorId") Long authorId);
}
