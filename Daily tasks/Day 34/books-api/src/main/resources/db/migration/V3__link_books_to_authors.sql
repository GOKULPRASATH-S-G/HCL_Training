-- V3: books point to authors with a foreign key instead of storing the name.
-- Existing data is kept: authors that exist only as book names are added first.

INSERT INTO authors (name)
SELECT DISTINCT b.author
FROM books b
LEFT JOIN authors a ON a.name = b.author
WHERE a.id IS NULL;

ALTER TABLE books ADD COLUMN author_id BIGINT NULL;

UPDATE books b
JOIN authors a ON a.name = b.author
SET b.author_id = a.id;

ALTER TABLE books MODIFY COLUMN author_id BIGINT NOT NULL;
ALTER TABLE books ADD CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors (id);

DROP INDEX idx_books_author ON books;
ALTER TABLE books DROP COLUMN author;
