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
import jakarta.persistence.Version;

/**
 * JPA entity: one row in the books table. Many books belong to one author (the owning side).
 * The @Version column makes concurrent updates fail instead of silently overwriting each other.
 */
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Incremented on every update. If two updates race, the second one is rejected. */
    @Version
    private Long version;

    @Column(nullable = false, length = 200)
    private String title;

    /**
     * EAGER here, so a book always arrives with its author and mapping to a response never
     * needs an extra query. The N+1 problem comes from this default on list queries; the fix is in BookRepository.
     */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "publication_year", nullable = false)
    private int year;

    /** True while a loan for this book is open. */
    @Column(nullable = false)
    private boolean borrowed;

    /** Required by JPA. */
    protected Book() {
    }

    public Book(Long id, String title, Author author, String isbn, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
        this.borrowed = false;
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public String getTitle() { return title; }
    public Author getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getYear() { return year; }
    public boolean isBorrowed() { return borrowed; }

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(Author author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setYear(int year) { this.year = year; }
    public void setBorrowed(boolean borrowed) { this.borrowed = borrowed; }
}
