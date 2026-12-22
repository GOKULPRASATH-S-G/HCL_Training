package com.training.booksapi.exception;

/**
 * Thrown when a member id does not exist. GlobalExceptionHandler turns it into a 404 ProblemDetail.
 */
public class MemberNotFoundException extends RuntimeException {

    public MemberNotFoundException(Long id) {
        super("Member with id " + id + " was not found");
    }
}
