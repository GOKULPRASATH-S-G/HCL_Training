package com.hcl.assignment10.strategy;

/** Strategy implementation that sends notifications via simulated email. */
public class EmailNotificationStrategy implements NotificationStrategy {

  @Override
  public String sendNotification(String recipient, String message) {
    String formatted = "[EMAIL to " + recipient + "] " + message;
    System.out.println(formatted);
    return formatted;
  }
}
