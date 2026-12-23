# Shelter Service

A Spring Boot REST microservice for managing shelters in the Pet Adoption & Veterinary Clinic Portal.

## Technology
- Java 21
- Spring Boot 3.5.8
- Spring Web
- Spring Data JPA
- PostgreSQL
- Bean Validation
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and Mockito

## Features
- Create, read, update and deactivate shelters
- Request and response DTO separation
- Bean validation
- Centralized error handling with ProblemDetail
- Pagination, sorting and city filtering
- Transaction management with `@Transactional`
- Optimistic locking field using `@Version`
- Swagger API documentation

## Database
Create a PostgreSQL database named `pet_portal`.

Default local connection:
- Host: localhost
- Port: 5432
- Database: pet_portal
- Username: postgres
- Password: postgres

Override credentials using `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables. Do not commit real credentials.

For this training project, Hibernate uses `ddl-auto=update`. For production, prefer versioned Flyway or Liquibase migrations.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/shelters` | Create shelter |
| GET | `/api/v1/shelters` | List shelters |
| GET | `/api/v1/shelters/{id}` | Get shelter |
| PUT | `/api/v1/shelters/{id}` | Update shelter |
| DELETE | `/api/v1/shelters/{id}` | Deactivate shelter |

List query parameters:
- `city` optional
- `page` default 0
- `size` default 10 (maximum 100)
- `sortBy` default `name`
- `direction` default `asc`

## Sample Request

```json
{
  "name": "Happy Paws Shelter",
  "address": "12 Main Road",
  "city": "Erode",
  "email": "contact@happypaws.com",
  "phone": "9876543210"
}
```

## Swagger
After starting the application, open:
- `http://localhost:8081/swagger-ui.html`
- `http://localhost:8081/v3/api-docs`

## Notes
- DELETE performs a soft deactivation by setting `active` to false.
- Authentication and role-based authorization are not included in this Day 35 service package; they are covered in later training days.
- This is a standalone Shelter Service starter and may need package/configuration alignment before merging into an existing multi-module repository.
