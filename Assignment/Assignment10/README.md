# Assignment 10 – SOLID and Design Patterns

##  Overview

This assignment demonstrates the implementation of SOLID principles and commonly used design patterns in Java.

The project focuses on the Single Responsibility Principle (SRP), Strategy Pattern, constructor injection, Factory Pattern, Adapter Pattern, Repository Pattern, and Builder Pattern.

A simple Student Management application is used to demonstrate how these principles and patterns improve code organization, flexibility, reusability, and maintainability.

##  Technologies Used

- Java 21
- Maven
- JUnit 5
- Object-Oriented Programming
- SOLID Principles
- Design Patterns


##  Implementation

###  Single Responsibility Principle (SRP)

Identified a class that performed student validation, database operations, and email sending.

Refactored the class by separating responsibilities into independent components:

- `StudentValidator` – Validates student information.
- `StudentRepository` – Handles student data operations.
- `StudentEmailService` – Handles student email notifications.
- `StudentService` – Coordinates the student-related operations.

This separation makes the application easier to maintain and modify.

###  Strategy Design Pattern

Implemented a common `NotificationStrategy` interface with two interchangeable implementations.

- `EmailNotificationStrategy`
- `ConsoleNotificationStrategy`

The notification algorithm can be changed without modifying the main service logic.

###  Constructor Injection

Implemented constructor injection by passing the `NotificationStrategy` abstraction into `StudentNotificationService`.

This reduces tight coupling and allows different notification implementations to be used.

###  Other Design Patterns

| Pattern | Implementation / Purpose |
|---|---|
| Factory | Creates objects through a factory class. |
| Adapter | Integrates a legacy SMS gateway with the notification interface. |
| Repository | Separates student data access from business logic. |
| Builder | Provides a structured way to create Student objects. |

###  Design Rationale

Created `design-rationale.md` to explain the selected SOLID principle and design patterns, their use cases, and their benefits.

It also explains why introducing unnecessary design patterns can increase complexity and make code harder to maintain.

##  Testing and Verification

JUnit 5 was used to test the implementation.

The following areas were verified:

- Student validation and responsibility separation.
- Strategy implementations.
- Constructor injection.
- Factory object creation.
- Adapter integration.
- Repository operations.
- Builder object creation.

Maven tests were executed to verify the application functionality.

##  Assignment Requirements

| No. | Requirement | Status |
|---|---|---|
| 1 | Identify and refactor an SRP violation | Completed |
| 2 | Implement Strategy interface with at least two algorithms | Completed |
| 3 | Use constructor injection with an abstraction | Completed |
| 4 | Demonstrate Factory, Adapter, Repository, and Builder patterns | Completed |
| 5 | Explain why unnecessary patterns can reduce maintainability | Completed |

##  Deliverables

- Complete Java source code.
- SRP refactoring implementation.
- Strategy interface and implementations.
- Constructor injection demonstration.
- Factory, Adapter, Repository, and Builder examples.
- `design-rationale.md`.
- JUnit test source files and test results.
- Application output screenshots.
- Project structure screenshots.

##  Conclusion

This assignment provided practical experience in applying SOLID principles and design patterns in Java.

The Single Responsibility Principle helped separate different responsibilities into independent classes. The Strategy Pattern demonstrated interchangeable algorithms, while constructor injection reduced tight coupling between components.

Factory, Adapter, Repository, and Builder patterns demonstrated different approaches to object creation, integration, data access, and object construction.

Overall, these concepts improve code readability, flexibility, reusability, and maintainability.