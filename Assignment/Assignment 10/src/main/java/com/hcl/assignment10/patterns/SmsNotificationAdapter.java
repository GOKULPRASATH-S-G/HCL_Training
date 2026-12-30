package com.hcl.assignment10.patterns;

import com.hcl.assignment10.strategy.NotificationStrategy;

/**
 * Adapter Pattern:
 *
 * <p>Wraps {@link LegacySmsGateway} so it conforms to {@link NotificationStrategy}, allowing the
 * incompatible legacy SMS gateway to be used interchangeably by {@code StudentNotificationService}.
 */
public class SmsNotificationAdapter implements NotificationStrategy {

  private final LegacySmsGateway legacySmsGateway;

  public SmsNotificationAdapter(LegacySmsGateway legacySmsGateway) {
    if (legacySmsGateway == null) {
      throw new IllegalArgumentException("LegacySmsGateway must not be null.");
    }
    this.legacySmsGateway = legacySmsGateway;
  }

  @Override
  public String sendNotification(String recipient, String message) {
    return legacySmsGateway.deliverSms(recipient, message);
  }
}
