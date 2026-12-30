package com.hcl.assignment10.patterns;

import com.hcl.assignment10.strategy.ConsoleNotificationStrategy;
import com.hcl.assignment10.strategy.EmailNotificationStrategy;
import com.hcl.assignment10.strategy.NotificationStrategy;

/**
 * Factory Pattern:
 *
 * <p>Centralizes creation of {@link NotificationStrategy} instances based on a channel name so
 * client code does not need to instantiate concrete strategy classes directly.
 */
public class NotificationStrategyFactory {

  public NotificationStrategy createStrategy(String channel) {
    if (channel == null) {
      throw new IllegalArgumentException("Channel must not be null.");
    }
    return switch (channel.trim().toUpperCase()) {
      case "EMAIL" -> new EmailNotificationStrategy();
      case "CONSOLE" -> new ConsoleNotificationStrategy();
      default -> throw new IllegalArgumentException("Unsupported channel: " + channel);
    };
  }
}
