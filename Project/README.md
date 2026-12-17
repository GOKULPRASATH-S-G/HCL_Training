# Pet Adoption and Veterinary Clinic Portal

A backend for pet adoption and a veterinary clinic. Shelters list pets, adopters apply, staff review and approve adoptions, and owners book vet appointments and track vaccinations.

## Tech stack

Java 21, Spring Boot 3.3, Spring Data JPA, PostgreSQL 16, Maven, Docker Compose, springdoc OpenAPI (Swagger), JUnit 5, MockMvc, H2 (tests), JaCoCo.

## Features

- Pet listings with status, filters, and paging
- Adoption applications, review, home visits, approval, and rejection
- One approved adoption per pet
- Adoption certificates
- Vet appointments with a double-booking check
- Visit records and vaccination records
- Vaccination schedules by species
- Daily reminder job for vaccinations due within 7 days
- Adoption statistics

## Project structure

```
src/main/java/com/petportal/
├── pet         pets, status, factory
├── adoption    applications, home visits, certificate
├── clinic      appointments, visit records
├── vaccination schedules (strategy), records, reminder job
├── report      adoption statistics
├── shelter     shelters
├── vet         vets
├── owner       owners
├── common      config, exception handling, correlation IDs
└── seed        sample data for the dev profile
```

## Getting started

### Prerequisites

- Docker Desktop (or Docker with Compose)
- Java 21 and Maven, only if you run the app without Docker

### 1. Create your environment file

```bash
cp .env.example .env
```

On Windows, use `copy .env.example .env`. Open `.env` and set `DB_PASSWORD`.

### 2. Start the stack

```bash
docker compose up --build
```

### 3. Open the app

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

The `dev` profile loads sample shelters, vets, and pets (Bruno, Coco, Luna, and Milo).

To reset the database and reload the sample data:

```bash
docker compose down -v
docker compose up --build
```

### Running without Docker for the app

Start only the database, then run the app with Maven:

```bash
docker compose up -d db
mvn spring-boot:run
```

On Windows, run `start.bat`. It reads `.env` for you.

## Running tests

```bash
mvn verify
```

This runs the unit and MockMvc tests on an in-memory H2 database. The coverage report is at `target/site/jacoco/index.html`.

## Configuration

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `DB_PASSWORD` | Yes | None | Database password |
| `CORS_ALLOWED_ORIGIN` | No | `http://localhost:5173` | Frontend origin allowed by CORS |

Never commit `.env`. It is listed in `.gitignore`.

## API overview

| Area | Endpoints |
|---|---|
| Pets | `GET /api/v1/pets`, `POST /api/v1/pets`, `GET /api/v1/pets/{id}`, `PUT /api/v1/pets/{id}`, `PATCH /api/v1/pets/{id}`, `DELETE /api/v1/pets/{id}` |
| Adoptions | `POST /api/v1/adoptions`, `GET /api/v1/adoptions`, `POST /api/v1/adoptions/{id}/review`, `POST /api/v1/adoptions/{id}/home-visits`, `POST /api/v1/adoptions/{id}/approve`, `POST /api/v1/adoptions/{id}/reject`, `GET /api/v1/adoptions/{id}/certificate` |
| Clinic | `POST /api/v1/appointments`, `PUT /api/v1/appointments/{id}`, `DELETE /api/v1/appointments/{id}`, `POST /api/v1/pets/{petId}/visits`, `GET /api/v1/pets/{petId}/visits`, `GET /api/v1/pets/{petId}/visits/page` |
| Vaccinations | `POST /api/v1/pets/{petId}/vaccinations`, `PUT /api/v1/pets/{petId}/vaccinations/{id}`, `DELETE /api/v1/pets/{petId}/vaccinations/{id}`, `GET /api/v1/pets/{petId}/vaccination-schedule` |
| Reports | `GET /api/v1/reports/adoptions/summary` |

The pet and adoption lists accept `page`, `size`, and `sort`. The default page size is 20, and the maximum is 100.

Errors use the RFC 9457 `ProblemDetail` format.

## Known limitations

- There is no login or role-based access yet. JWT security is planned.
- Reminders are logged but not yet sent by email or SMS.
- The app runs as a single service. Splitting it into microservices is planned for a later phase.