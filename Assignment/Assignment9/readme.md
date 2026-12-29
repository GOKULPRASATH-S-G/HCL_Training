# Assignment 9 – Logging and Monitoring

## 1. Overview

This assignment focuses on implementing application logging and understanding basic production monitoring in a Spring Boot application.

The existing Student Management REST API from Assignment 6 was reused and enhanced with SLF4J logging, request correlation IDs, log sanitization, and a production monitoring checklist.

## 2. Technologies Used

- Java 21
- Spring Boot 3.3.5
- Maven
- SLF4J
- Logback
- Spring Web
- Spring Data JPA
- PostgreSQL
- Swagger UI / OpenAPI
- MDC (Mapped Diagnostic Context)


## 3. Implementation

### 3.1 SLF4J Logging

Added SLF4J logging to the StudentService class using Logger and LoggerFactory.

Log messages were added to student operations such as:
- Fetching all students.
- Fetching a student by ID.
- Creating a student.
- Updating a student.
- Deleting a student.

### 3.2 Log Levels

Appropriate logging levels were used:

| Log Level | Purpose |
|---|---|
| INFO | Normal application activities |
| WARN | Validation failures and expected issues |
| ERROR | Unexpected application or service failures |

### 3.3 Request Correlation ID

Created a `RequestIdFilter` class by extending `OncePerRequestFilter`.

- Generates a unique UUID for each incoming HTTP request.
- Stores the ID using MDC.
- Adds the ID to the response header as `X-Request-ID`.
- Removes the MDC value after request processing.

Configured the console logging pattern in `application.properties` to display the correlation ID.

### 3.4 Log Sanitization

Reviewed logging statements to avoid exposing sensitive information.

The application avoids logging:
- Passwords.
- Authentication tokens.
- Database credentials.
- Unnecessary personal information.

### 3.5 Production Monitoring

Created `monitoring-checklist.md` covering:

- Application availability.
- API response latency.
- Application errors.
- CPU and memory utilization.
- Database connectivity and storage.
- Security and log monitoring.

## 4. Testing and Verification

The following checks were performed:

- Verified application logging during student operations.
- Tested API requests using Swagger UI.
- Verified that the `X-Request-ID` response header was generated.
- Checked that the correlation ID appeared in application console logs.
- Reviewed log messages for sensitive information.
- Tested invalid student input to verify validation handling.


## 5. Conclusion

This assignment provided practical experience with application logging and basic production monitoring in Spring Boot. SLF4J was used to record application activities, and MDC was used to track individual HTTP requests through unique correlation IDs.

Log sanitization helps protect sensitive information, while the monitoring checklist provides a foundation for maintaining application availability, performance, reliability, and security.