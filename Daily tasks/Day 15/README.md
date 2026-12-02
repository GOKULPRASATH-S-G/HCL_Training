# Day 15 – Optional & Date/Time

## Overview

This project is part of the HCL Training daily tasks. It demonstrates the use of Java's `Optional` class and the modern `java.time` API to handle subscription details, expiry dates, grace periods, and date-time calculations.

## Topics Covered

### Optional
- `Optional.of()`
- `Optional.ofNullable()`
- `Optional.empty()`
- `map()`
- `flatMap()`
- `orElse()`
- `orElseGet()`
- `orElseThrow()`
- Using custom exceptions
- When not to use Optional (fields and method parameters)

### Java Date and Time API
- `LocalDate`
- `LocalDateTime`
- `ZonedDateTime`
- `Duration`
- `Period`
- `DateTimeFormatter`
- Time zone conversion
- IST and UTC

## Daily Hands-on Task

### Subscription Calculator

The application calculates and displays:

- Subscription details
- Subscription expiry date
- Days remaining
- Grace period and grace period end date
- Subscription period
- Current date and time
- IST to UTC conversion
- Working hours using Duration
- Custom exception handling for missing subscriptions
- Default values using Optional
- Subscription status

## Technologies Used

- Java 21
- Maven
- Java Time API

## Expected Result

The application successfully calculates subscription dates and durations, converts time zones, handles missing subscription records, and displays the subscription status.

