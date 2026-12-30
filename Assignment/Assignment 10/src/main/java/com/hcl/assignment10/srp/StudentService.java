package com.hcl.assignment10.srp;

import com.hcl.assignment10.model.Student;

/**
 * Coordinates student registration across dedicated collaborators without implementing validation,
 * storage, or email delivery itself.
 */
public class StudentService {

  private final StudentValidator studentValidator;
  private final StudentRepository studentRepository;
  private final StudentEmailService studentEmailService;

  public StudentService(
      StudentValidator studentValidator,
      StudentRepository studentRepository,
      StudentEmailService studentEmailService) {
    this.studentValidator = studentValidator;
    this.studentRepository = studentRepository;
    this.studentEmailService = studentEmailService;
  }

  public void registerStudent(Student student) {
    studentValidator.validate(student);
    studentRepository.save(student);
    studentEmailService.sendWelcomeEmail(student);
  }
}
