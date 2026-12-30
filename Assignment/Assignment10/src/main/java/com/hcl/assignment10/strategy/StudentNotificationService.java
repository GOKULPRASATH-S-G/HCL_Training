package com.hcl.assignment10.strategy;

import com.hcl.assignment10.model.Student;

/**
 * Task 3 (Constructor Injection):
 *
 * <p>Depends on the {@link NotificationStrategy} abstraction rather than a concrete implementation,
 * allowing different notification algorithms to be injected via the constructor without modifying
 * this class.
 */
public class StudentNotificationService {

  private final NotificationStrategy notificationStrategy;

  public StudentNotificationService(NotificationStrategy notificationStrategy) {
    if (notificationStrategy == null) {
      throw new IllegalArgumentException("NotificationStrategy must not be null.");
    }
    this.notificationStrategy = notificationStrategy;
  }

  public String notifyStudent(Student student, String message) {
    return notificationStrategy.sendNotification(student.getEmail(), message);
  }
}
