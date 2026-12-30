package com.hcl.assignment10.srp;

import com.hcl.assignment10.model.Student;

/** Responsibility 1 (SRP): Validates student data only. */
public class StudentValidator {

  public void validate(Student student) {
    if (student == null) {
      throw new IllegalArgumentException("Student must not be null.");
    }
    if (student.getId() == null || student.getId().isBlank()) {
      throw new IllegalArgumentException("Student ID must not be blank.");
    }
    if (student.getName() == null || student.getName().isBlank()) {
      throw new IllegalArgumentException("Student name must not be blank.");
    }
    if (student.getEmail() == null || !student.getEmail().contains("@")) {
      throw new IllegalArgumentException("Valid student email is required.");
    }
  }
}
