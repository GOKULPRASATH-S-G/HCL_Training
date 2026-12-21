-- V1: the schema for authors and books.
-- Flyway runs this file once, records it in flyway_schema_history, and never runs it again.

CREATE TABLE authors (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_authors_name UNIQUE (name)
);

CREATE TABLE books (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(200) NOT NULL,
    isbn             VARCHAR(20)  NOT NULL,
    publication_year INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_books_isbn UNIQUE (isbn)
);

CREATE INDEX idx_books_author ON books (author);
