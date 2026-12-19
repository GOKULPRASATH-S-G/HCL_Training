package com.training.booksapi.exception;

/**
 * Thrown when a book id does not exist. GlobalExceptionHandler turns it into a 404 ProblemDetail.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book with id " + id + " was not found");
    }
}
