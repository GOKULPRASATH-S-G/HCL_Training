package com.hcl.assignment10.strategy;

/** Strategy implementation that prints notifications to the console. */
public class ConsoleNotificationStrategy implements NotificationStrategy {

  @Override
  public String sendNotification(String recipient, String message) {
    String formatted = "[CONSOLE for " + recipient + "] " + message;
    System.out.println(formatted);
    return formatted;
  }
}
