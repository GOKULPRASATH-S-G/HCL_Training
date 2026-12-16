# Day 26 – Spring Boot Fundamentals

## Project: Shelter Service

### Objective

To develop the first domain microservice, Shelter Service, using Spring Boot and understand Spring Boot fundamentals, auto-configuration, dependency management, externalized configuration, profiles, and DevTools.

### Concepts Covered

- Spring Boot and Spring Initializr
- Spring Boot Starters
- Auto-configuration and conditional beans
- Layered package structure
- `application.properties` / `application.yml`
- `@ConfigurationProperties`
- Spring Profiles (Dev and Prod)
- Spring Boot Actuator
- Spring Boot DevTools

### Technologies Used

- Java 21
- Spring Boot 4.0.10
- Maven
- Spring Boot WebMVC
- Spring Boot Actuator
- Spring Boot DevTools

### Project Features

- Created a standalone Shelter Service using Spring Boot.
- Implemented REST API endpoints.
- Externalized application settings using `@ConfigurationProperties`.
- Configured separate Development and Production profiles.
- Used different server ports for Dev and Prod environments.
- Integrated Spring Boot Actuator for application monitoring.
- Verified automatic configuration using the debug report.
- Enabled automatic application restart using DevTools.

### API Endpoints

| Endpoint                   | Purpose                                    |
| -------------------------- | ------------------------------------------ |
| `/api/shelter`             | Shelter service welcome response           |
| `/api/shelter/config`      | Displays configured application properties |
| `/api/shelter/environment` | Displays the active environment            |
| `/actuator/health`         | Checks application health                  |
| `/actuator/info`           | Displays application information           |

### Profile Configuration

| Profile | Port | Environment |
| ------- | ---: | ----------- |
| Dev     | 8081 | Development |
| Prod    | 8082 | Production  |

The environment endpoint was tested successfully for both profiles.

### Configuration Properties

The application uses `@ConfigurationProperties` to externalize three settings:

- Application name
- Application version
- Maximum pets

These values can be configured separately without changing the Java source code.

### Auto-Configuration

Spring Boot auto-configuration was inspected using the `--debug` argument.

The Conditions Evaluation Report was reviewed to understand:

- Positive matches
- Negative matches
- Conditional bean creation
- Auto-configuration exclusions

### DevTools Verification

Spring Boot DevTools was added as a runtime dependency.

Automatic restart was verified by changing a Java class and observing the application restart with the `restartedMain` thread.

### Definition of Done

- [x] Spring Boot application created.
- [x] WebMVC and Actuator dependencies configured.
- [x] Layered package structure created.
- [x] Three settings externalized using `@ConfigurationProperties`.
- [x] Dev profile tested successfully.
- [x] Prod profile tested successfully.
- [x] Auto-configuration report generated and inspected.
- [x] DevTools automatic restart verified.
- [x] Service skeleton pushed to GitHub.

### Conclusion

Successfully developed and tested the Shelter Service using Spring Boot. Practised auto-configuration, externalized configuration, environment-specific profiles, Actuator monitoring, and DevTools automatic restart.
