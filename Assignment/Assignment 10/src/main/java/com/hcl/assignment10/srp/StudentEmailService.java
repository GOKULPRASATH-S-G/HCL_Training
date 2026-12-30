package com.hcl.assignment10.srp;

import com.hcl.assignment10.model.Student;

/** Responsibility 3 (SRP): Handles simulated welcome/registration emails only. */
public class StudentEmailService {

  public String sendWelcomeEmail(Student student) {
    String confirmation =
        "Welcome email sent to " + student.getEmail() + " for student " + student.getName();
    System.out.println("[StudentEmailService] " + confirmation);
    return confirmation;
  }
}
