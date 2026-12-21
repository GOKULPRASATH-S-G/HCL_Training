package com.training.booksapi.model;

/**
 * Entity: an author. Books refer to an author by name for now;
 * a real foreign key comes with JPA on Day 32.
 */
public class Author {

    private final Long id;
    private final String name;

    public Author(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
