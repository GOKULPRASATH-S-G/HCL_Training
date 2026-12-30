package com.hcl.assignment10;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import org.junit.jupiter.api.Test;

class Assignment10Test {

    @Test
    void srpClassesValidatePersistAndCoordinateStudentRegistration() {
        StudentRepository repository = new StudentRepository();
        StudentService service = new StudentService(new StudentValidator(), repository, new StudentEmailService());

        Student validStudent = new Student("STU-1", "Asha", "asha@example.com");
        service.registerStudent(validStudent);

        SrpViolationStudentManager violationManager = new SrpViolationStudentManager();
        violationManager.registerStudent(validStudent);

        assertAll(
                () -> assertTrue(repository.findById("STU-1").isPresent()),
                () -> assertEquals(1, repository.count()),
                () -> assertEquals("Asha", violationManager.findById("STU-1").getName()),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> service.registerStudent(new Student("STU-2", "Bad", "invalid-email"))));
    }

    @Test
    void strategyAndConstructorInjectionSupportInterchangeableAlgorithms() {
        Student student = new Student("STU-2", "Ravi", "ravi@example.com");

        StudentNotificationService emailService = new StudentNotificationService(new EmailNotificationStrategy());
        StudentNotificationService consoleService = new StudentNotificationService(new ConsoleNotificationStrategy());

        assertAll(
                () -> assertEquals(
                        "[EMAIL to ravi@example.com] Hello",
                        emailService.notifyStudent(student, "Hello")),
                () -> assertEquals(
                        "[CONSOLE for ravi@example.com] Hello",
                        consoleService.notifyStudent(student, "Hello")));
    }

    @Test
    void factoryCreatesExpectedNotificationStrategy() {
        NotificationStrategyFactory factory = new NotificationStrategyFactory();

        assertAll(
                () -> assertInstanceOf(
                        EmailNotificationStrategy.class, factory.createStrategy("email")),
                () -> assertInstanceOf(
                        ConsoleNotificationStrategy.class, factory.createStrategy("CONSOLE")),
                () -> assertThrows(
                        IllegalArgumentException.class, () -> factory.createStrategy("UNKNOWN")));
    }

    @Test
    void adapterIntegratesLegacySmsGatewayWithNotificationStrategy() {
        NotificationStrategy adapter = new SmsNotificationAdapter(new LegacySmsGateway());

        String result = adapter.sendNotification(
                "9876543210",
                "Class rescheduled");

        assertEquals(
                "[LEGACY SMS to 9876543210] Class rescheduled",
                result);
    }

    @Test
    void repositoryStoresAndRetrievesCourses() {
        CourseRepository repository = new InMemoryCourseRepository();
        repository.save(new Course("CS101", "Java Basics", 4));

        assertAll(
                () -> assertTrue(repository.findByCode("CS101").isPresent()),
                () -> assertEquals("Java Basics", repository.findByCode("CS101").get().getTitle()),
                () -> assertEquals(1, repository.findAll().size()));
    }

    @Test
    void builderCreatesStudentProfileWithDefaultsAndOptionalFields() {
        StudentProfile profile = new StudentProfile.Builder("STU-4", "Kiran")
                .department("ECE")
                .gpa(8.7)
                .scholarshipEligible(true)
                .build();

        assertAll(
                () -> assertEquals("STU-4", profile.getId()),
                () -> assertEquals("Kiran", profile.getName()),
                () -> assertEquals("ECE", profile.getDepartment()),
                () -> assertEquals(8.7, profile.getGpa()),
                () -> assertTrue(profile.isScholarshipEligible()));
    }
}
