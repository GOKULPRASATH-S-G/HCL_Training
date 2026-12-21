# Day 31 – API Documentation

## Overview

This task focuses on documenting REST APIs using **OpenAPI 3.0 and Swagger** in a Spring Boot application.

The objective is to generate interactive API documentation, describe endpoints with request and response examples, and validate the generated OpenAPI specification.

## Topics Covered

- OpenAPI 3.0
- Swagger UI
- `springdoc-openapi`
- `@Operation`
- `@ApiResponse`
- `@Schema`
- API request and response examples
- Contract-first vs Code-first approach
- OpenAPI specification validation

## Hands-on Task

Extended the Books API by adding Swagger documentation.

The implementation includes:

- Added the compatible `springdoc-openapi` dependency.
- Generated API documentation automatically.
- Documented endpoints with descriptions.
- Added request and response examples.
- Documented possible HTTP error responses.
- Exported the `openapi.json` specification.
- Validated the generated OpenAPI specification.

## Important URLs

| Purpose | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| OpenAPI YAML | `http://localhost:8080/v3/api-docs.yaml` |

## Project Task

Documented all endpoints of the project's domain modules using Swagger, including request examples, response examples and HTTP error codes.


## Learning Outcome

- Understood the purpose of API documentation.
- Learned the difference between OpenAPI and Swagger UI.
- Understood how `springdoc-openapi` generates documentation.
- Learned to document endpoints using Swagger annotations.
- Understood contract-first and code-first approaches.
- Learned how to validate an OpenAPI specification.
