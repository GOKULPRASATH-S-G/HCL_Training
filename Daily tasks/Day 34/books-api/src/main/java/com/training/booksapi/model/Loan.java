package com.training.booksapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * JPA entity: one open loan of a book to a borrower.
 */
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Read-only copy of the foreign key, so the book id can be read without loading the book. */
    @Column(name = "book_id", nullable = false, insertable = false, updatable = false)
    private Long bookId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "borrower_name", nullable = false, length = 100)
    private String borrowerName;

    @Column(name = "borrowed_at", nullable = false)
    private LocalDateTime borrowedAt;

    /** Required by JPA. */
    protected Loan() {
    }

    public Loan(Book book, String borrowerName, LocalDateTime borrowedAt) {
        this.book = book;
        this.bookId = book.getId();
        this.borrowerName = borrowerName;
        this.borrowedAt = borrowedAt;
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public Book getBook() { return book; }
    public String getBorrowerName() { return borrowerName; }
    public LocalDateTime getBorrowedAt() { return borrowedAt; }
}
