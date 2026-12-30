package com.hcl.assignment10;

import com.hcl.assignment10.model.Course;
import com.hcl.assignment10.model.Student;
import com.hcl.assignment10.patterns.CourseRepository;
import com.hcl.assignment10.patterns.InMemoryCourseRepository;
import com.hcl.assignment10.patterns.LegacySmsGateway;
import com.hcl.assignment10.patterns.NotificationStrategyFactory;
import com.hcl.assignment10.patterns.SmsNotificationAdapter;
import com.hcl.assignment10.patterns.StudentProfile;
import com.hcl.assignment10.srp.SrpViolationStudentManager;
import com.hcl.assignment10.srp.StudentEmailService;
import com.hcl.assignment10.srp.StudentRepository;
import com.hcl.assignment10.srp.StudentService;
import com.hcl.assignment10.srp.StudentValidator;
import com.hcl.assignment10.strategy.ConsoleNotificationStrategy;
import com.hcl.assignment10.strategy.EmailNotificationStrategy;
import com.hcl.assignment10.strategy.NotificationStrategy;
import com.hcl.assignment10.strategy.StudentNotificationService;

/** Demonstrates Tasks 1 to 4 of Assignment 10 (SOLID and Design Patterns). */
public class Main {

  public static void main(String[] args) {
    Student asha = new Student("STU-101", "Asha Raman", "asha@example.com");

    System.out.println("=== TASK 1: SINGLE RESPONSIBILITY PRINCIPLE (SRP) ===");
    SrpViolationStudentManager violationManager = new SrpViolationStudentManager();
    violationManager.registerStudent(asha);

    StudentService studentService =
        new StudentService(
            new StudentValidator(), new StudentRepository(), new StudentEmailService());
    studentService.registerStudent(asha);

    System.out.println("\n=== TASK 2 & 3: STRATEGY PATTERN + CONSTRUCTOR INJECTION ===");
    StudentNotificationService emailNotifier =
        new StudentNotificationService(new EmailNotificationStrategy());
    emailNotifier.notifyStudent(asha, "Your Java module starts at 10:00 AM.");

    StudentNotificationService consoleNotifier =
        new StudentNotificationService(new ConsoleNotificationStrategy());
    consoleNotifier.notifyStudent(asha, "Your Java module starts at 10:00 AM.");

    System.out.println("\n=== TASK 4A: FACTORY PATTERN ===");
    NotificationStrategyFactory factory = new NotificationStrategyFactory();
    NotificationStrategy factoryStrategy = factory.createStrategy("EMAIL");
    new StudentNotificationService(factoryStrategy)
        .notifyStudent(asha, "Strategy created using Factory Pattern.");

    System.out.println("\n=== TASK 4B: ADAPTER PATTERN ===");
    NotificationStrategy smsAdapter = new SmsNotificationAdapter(new LegacySmsGateway());
    new StudentNotificationService(smsAdapter)
        .notifyStudent(asha, "Legacy SMS gateway adapted to NotificationStrategy.");

    System.out.println("\n=== TASK 4C: REPOSITORY PATTERN ===");
    CourseRepository courseRepository = new InMemoryCourseRepository();
    courseRepository.save(new Course("CS201", "SOLID and Design Patterns", 4));
    courseRepository.save(new Course("CS202", "Spring Boot Fundamentals", 3));
    System.out.println("Stored courses: " + courseRepository.findAll());

    System.out.println("\n=== TASK 4D: BUILDER PATTERN ===");
    StudentProfile profile =
        new StudentProfile.Builder("STU-101", "Asha Raman")
            .email("asha@example.com")
            .department("Computer Science")
            .gpa(9.1)
            .scholarshipEligible(true)
            .build();
    System.out.println("Built profile: " + profile);
  }
}
