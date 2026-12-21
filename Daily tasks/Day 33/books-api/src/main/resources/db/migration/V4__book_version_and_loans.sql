-- V4: optimistic locking (@Version) and loans for the borrow operation.

ALTER TABLE books
    ADD COLUMN version  BIGINT  NOT NULL DEFAULT 0,
    ADD COLUMN borrowed BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE loans (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    book_id       BIGINT       NOT NULL,
    borrower_name VARCHAR(100) NOT NULL,
    borrowed_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books (id),
    INDEX idx_loans_borrower (borrower_name)
);
