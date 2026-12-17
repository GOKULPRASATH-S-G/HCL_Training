# Pet Adoption and Veterinary Clinic Portal

A backend for pet adoption and a veterinary clinic. Shelters list pets, adopters apply, staff review and approve adoptions, and owners book vet appointments and track vaccinations.

## Tech stack

Java 21, Spring Boot, Spring Data JPA, PostgreSQL 16, Maven, Docker Compose, springdoc OpenAPI (Swagger).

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

The codebase is organised by layer under `com.petportal` so controllers, services, repositories, domain models, and supporting components are separated by responsibility.

```
src/main/java/com/petportal/
├── PetPortalApplication.java
├── controller  REST controllers (pets, adoptions, clinic, vaccinations, reports, users)
├── service     application business services and workflows
├── repository  Spring Data JPA repositories
├── model       JPA entities, domain value types, enums, and converters
├── dto         request and response DTOs
├── factory     pet profile factory
├── strategy    species-specific vaccination schedule strategies
├── job         scheduled reminder job
├── common      config, exception handling, filters, and demo role interceptor
└── seed        sample data and demo user seeders for the dev profile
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
| Users | `GET /api/v1/users`, `POST /api/v1/users`, `GET /api/v1/users/{id}`, `PUT /api/v1/users/{id}`, `PATCH /api/v1/users/{id}`, `DELETE /api/v1/users/{id}` |

The pet and adoption lists accept `page`, `size`, and `sort`. The default page size is 20, and the maximum is 100.

Errors use the RFC 9457 `ProblemDetail` format.

## Demo roles

> **Warning:** The `X-Demo-User` header is a **role selector for demonstration only, not authentication**. There are no passwords, login endpoints, or tokens, and anyone can send any email in the header.

Protected endpoints require the `X-Demo-User` HTTP header containing one of the seeded demo user emails (`dev` profile):

| Email | Role | Notes |
|---|---|---|
| `admin@petportal.local` | `ADMIN` | Full access to all endpoints |
| `staff@petportal.local` | `SHELTER_STAFF` | Linked to the first shelter |
| `vet@petportal.local` | `VETERINARIAN` | Linked to the first vet |
| `asha@example.com` | `ADOPTER` | Restricted to her own applications, appointments, and pet visit history |

### Role permissions

| Endpoints | Allowed roles |
|---|---|
| `GET /api/v1/pets`, `GET /api/v1/pets/{id}` | Public (no header required) |
| `POST /api/v1/pets`, `PUT /api/v1/pets/{id}`, `PATCH /api/v1/pets/{id}`, `DELETE /api/v1/pets/{id}` | `SHELTER_STAFF`, `ADMIN` |
| `POST /api/v1/adoptions` | `ADOPTER` (email must match caller) |
| `GET /api/v1/adoptions`, `POST /api/v1/adoptions/{id}/review`, `POST /api/v1/adoptions/{id}/home-visits`, `POST /api/v1/adoptions/{id}/approve`, `POST /api/v1/adoptions/{id}/reject`, `GET /api/v1/adoptions/{id}/certificate` | `SHELTER_STAFF`, `ADMIN` |
| `POST /api/v1/appointments`, `PUT /api/v1/appointments/{id}`, `DELETE /api/v1/appointments/{id}` | `ADOPTER` (own pet only), `ADMIN` |
| `POST /api/v1/pets/{petId}/visits` | `VETERINARIAN`, `ADMIN` |
| `GET /api/v1/pets/{petId}/visits`, `GET /api/v1/pets/{petId}/visits/page` | `VETERINARIAN`, `ADMIN`, `ADOPTER` (own pet only) |
| `POST /api/v1/pets/{petId}/vaccinations`, `PUT /api/v1/pets/{petId}/vaccinations/{id}`, `DELETE /api/v1/pets/{petId}/vaccinations/{id}`, `GET /api/v1/pets/{petId}/vaccination-schedule` | `VETERINARIAN`, `ADMIN` |
| `GET /api/v1/reports/adoptions/summary` | `ADMIN` |
| `GET /api/v1/users`, `GET /api/v1/users/{id}`, `POST /api/v1/users`, `PUT /api/v1/users/{id}`, `PATCH /api/v1/users/{id}`, `DELETE /api/v1/users/{id}` | `ADMIN` |

