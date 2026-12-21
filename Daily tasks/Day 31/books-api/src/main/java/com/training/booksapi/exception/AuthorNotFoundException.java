package com.training.booksapi.exception;

/**
 * Thrown when an author id does not exist. GlobalExceptionHandler turns it into a 404 ProblemDetail.
 */
public class AuthorNotFoundException extends RuntimeException {

    public AuthorNotFoundException(Long id) {
        super("Author with id " + id + " was not found");
    }
}
