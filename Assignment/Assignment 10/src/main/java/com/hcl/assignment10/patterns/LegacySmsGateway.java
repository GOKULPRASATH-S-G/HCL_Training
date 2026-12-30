package com.hcl.assignment10.patterns;

/**
 * Legacy/external SMS sender whose method signature does not match {@link
 * com.hcl.assignment10.strategy.NotificationStrategy}.
 */
public class LegacySmsGateway {

  public String deliverSms(String phoneNumber, String textBody) {
    String log = "[LEGACY SMS to " + phoneNumber + "] " + textBody;
    System.out.println(log);
    return log;
  }
}
