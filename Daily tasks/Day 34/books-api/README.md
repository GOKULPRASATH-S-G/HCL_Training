# Day 34 – AI Review Log

## Overview

This task focuses on using AI coding assistants to generate and review application code. The generated code is manually inspected to identify potential issues, improve implementation quality, and verify correctness through testing.

## Topics Covered

- AI-assisted code generation
- Reviewing AI-generated code
- Identifying logical and implementation errors
- Input validation
- Code quality and readability
- Correcting AI-generated code
- Testing and verification

## AI Review Task

Used an AI coding assistant to generate a Spring Boot REST API endpoint for registering pets in the Pet Adoption & Veterinary Clinic Portal.

Reviewed the generated controller implementation and identified missing request validation.

## Issue Identified

The initial controller did not use `@Valid` for the incoming request DTO. This could allow invalid input to reach the service layer.

## Improvement Implemented

- Added `@Valid` to the controller request body.
- Added `@NotBlank` validation for required fields.
- Added `@Positive` validation for pet age.
- Changed the successful creation response to HTTP 201 Created.

## Testing

The implementation should be verified using Postman with:

- Valid pet registration details.
- Empty pet name.
- Empty species.
- Invalid age.

## Learning Outcomes

- Understand the limitations of AI-generated code.
- Identify missing validation and implementation issues.
- Improve code quality through manual review.
- Verify generated code using practical testing.
