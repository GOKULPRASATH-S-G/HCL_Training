-- V2: starting data. Runs once, the first time the app starts against an empty database.
-- After that the data lives in MySQL and survives restarts.

INSERT INTO authors (name) VALUES
    ('Robert C. Martin'),
    ('Joshua Bloch'),
    ('Kathy Sierra');

INSERT INTO books (title, author, isbn, publication_year) VALUES
    ('Clean Code',       'Robert C. Martin', '9780132350884', 2008),
    ('Effective Java',   'Joshua Bloch',     '9780134685991', 2018),
    ('Head First Java',  'Kathy Sierra',     '9780596009205', 2005);
