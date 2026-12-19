# Day 30 – Validation & Error Handling

## Overview

This task focuses on implementing request validation and centralized exception handling in a Spring Boot REST API.

The objective is to ensure that invalid input is rejected with appropriate HTTP status codes and structured error responses.

## Topics Covered

- Bean Validation
- `@Valid`
- Validation constraints:
  - `@NotBlank`
  - `@Email`
  - `@Size`
  - `@Positive`
  - `@Future`
- Custom validation annotations
- `@RestControllerAdvice`
- `ProblemDetail` (RFC 7807)
- Field-level validation errors
- Mapping exceptions to HTTP status codes

## Hands-on Task

Extended the Books API with validation and global error handling.

The implementation includes:

- Added validation constraints to request DTOs.
- Used `@Valid` in controller methods to trigger validation.
- Implemented a custom `@ValidIsbn` annotation.
- Created a custom validator for ISBN validation.
- Implemented global exception handling using `@RestControllerAdvice`.
- Returned structured `ProblemDetail` responses for validation failures.
- Mapped application exceptions to appropriate HTTP status codes.

## Project Task

Applied validation to every request DTO in the project and implemented a global exception handler.

Added one custom validator to enforce a business rule.

## Example Error Response

```json
{
  "type": "about:blank",
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more fields contain invalid values.",
  "errors": {
    "title": "Title is required",
    "price": "Price must be positive"
  }
}
```

## Deliverables

- Error response samples
- Validated request DTOs
- Global exception handler
- Custom validation annotation and validator

## Learning Outcomes

- Understood how Bean Validation works in Spring Boot.
- Learned how `@Valid` triggers request validation.
- Implemented custom validation logic.
- Understood centralized exception handling.
- Learned how to return structured `ProblemDetail` responses.
- Understood how to map exceptions to suitable HTTP status codes.