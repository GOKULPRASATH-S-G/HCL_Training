# Assignment 6 – Student Management REST API

## Overview

This assignment focuses on developing a RESTful web service using Spring Boot to manage student records. The application supports CRUD operations, input validation, centralized exception handling, and API documentation using OpenAPI.

## Technologies Used

- Java 21
- Spring Boot 3.3.5
- Maven
- Spring Web
- Spring Data JPA
- PostgreSQL
- Hibernate
- Bean Validation
- Springdoc OpenAPI
- Swagger UI


## Implementation

### 1. Student Management

- Created a Student entity to represent student records.
- Used PostgreSQL to store student information.
- Implemented repository operations using Spring Data JPA.

### 2. Layered Architecture

- **Controller:** Handles incoming REST API requests.
- **Service:** Contains business logic and student management operations.
- **Repository:** Handles database interactions.
- **Entity:** Represents the student database table.
- **DTO:** Transfers request and response data between the API and clients.
- **Exception:** Handles application errors centrally.

### 3. CRUD Operations

Implemented the following REST API methods:

| HTTP Method | Endpoint | Operation |
|---|---|---|
| GET | `/api/students` | Retrieve all students |
| GET | `/api/students/{id}` | Retrieve student by ID |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Update complete student details |
| PATCH | `/api/students/{id}` | Update selected student details |
| DELETE | `/api/students/{id}` | Delete a student |

### 4. Validation and Exception Handling

- Implemented Bean Validation using annotations such as `@NotBlank`, `@Email`, `@Min`, and `@Max`.
- Used `@Valid` to validate incoming request data.
- Implemented custom exceptions for student not found and duplicate email.
- Used `@RestControllerAdvice` for centralized exception handling.
- Returned appropriate HTTP status codes for different errors.

### 5. API Documentation

- Integrated Springdoc OpenAPI.
- Used Swagger UI to view and test API endpoints.
- Documented request and response formats.

## Testing and Verification

- Verified Maven compilation and test execution.
- Tested all CRUD operations using Swagger UI.
- Verified request validation and error handling.
- Tested duplicate email and student-not-found scenarios.
- Confirmed successful database connectivity with PostgreSQL.


## Conclusion

Successfully developed and tested a Student Management REST API using Spring Boot and PostgreSQL. The application demonstrates RESTful CRUD operations, layered architecture, input validation, centralized exception handling, and API documentation using OpenAPI.