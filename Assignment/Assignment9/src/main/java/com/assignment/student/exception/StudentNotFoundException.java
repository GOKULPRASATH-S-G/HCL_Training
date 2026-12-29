package com.assignment.student.exception;

/**
 * Thrown when a requested student ID does not exist in the database.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student not found with id: " + id);
    }
}
