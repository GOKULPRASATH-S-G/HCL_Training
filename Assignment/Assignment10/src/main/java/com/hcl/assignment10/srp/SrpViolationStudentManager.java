package com.hcl.assignment10.srp;

import com.hcl.assignment10.model.Student;
import java.util.HashMap;
import java.util.Map;

/**
 * BEFORE REFACTORING (SRP Violation Example):
 *
 * <p>This single class violates the Single Responsibility Principle because it has THREE separate
 * reasons to change:
 *
 * <ol>
 *   <li>Validation rules change (e.g., email format or name rules).
 *   <li>Database storage mechanism changes (e.g., Map to PostgreSQL/JDBC).
 *   <li>Email sending format or provider changes.
 * </ol>
 */
public class SrpViolationStudentManager {

  private final Map<String, Student> database = new HashMap<>();

  public void registerStudent(Student student) {
    // Responsibility 1: Student validation
    if (student == null || student.getId() == null || student.getId().isBlank()) {
      throw new IllegalArgumentException("Student ID is required.");
    }
    if (student.getName() == null || student.getName().isBlank()) {
      throw new IllegalArgumentException("Student name is required.");
    }
    if (student.getEmail() == null || !student.getEmail().contains("@")) {
      throw new IllegalArgumentException("Valid student email is required.");
    }

    // Responsibility 2: Simulated database operation
    database.put(student.getId(), student);
    System.out.println("[ViolationManager DB] Saved student: " + student.getId());

    // Responsibility 3: Simulated email sending
    System.out.println(
        "[ViolationManager Email] Welcome email sent to " + student.getEmail());
  }

  public Student findById(String id) {
    return database.get(id);
  }
}
