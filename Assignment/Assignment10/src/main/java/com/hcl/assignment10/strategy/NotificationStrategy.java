package com.hcl.assignment10.strategy;

/** Strategy interface defining an interchangeable notification algorithm for students. */
public interface NotificationStrategy {

  String sendNotification(String recipient, String message);
}
