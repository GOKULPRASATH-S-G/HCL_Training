package com.assignment.student.exception;

/**
 * Thrown when attempting to register or update a student with an email already in use.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A student with email '" + email + "' already exists");
    }
}
