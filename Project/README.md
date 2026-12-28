# Pet Adoption and Veterinary Clinic Portal

A backend for pet adoption and a veterinary clinic. Shelters list pets, adopters register and apply, staff review and approve adoptions, and owners book vet appointments and track vaccinations.

## Tech stack

Java 21, Spring Boot 3.3, Spring Security (stateless JWT), Spring Data JPA, Flyway, PostgreSQL 16, Maven, Docker Compose, springdoc OpenAPI (Swagger).

## Features

- JWT Bearer authentication (`POST /api/v1/auth/register`, `/login`, `/refresh`, `/logout`, `GET /api/v1/auth/me`) with BCrypt (strength 12) password hashing and opaque refresh-token rotation
- Role-based access control (`ADMIN`, `SHELTER_STAFF`, `VETERINARIAN`, `ADOPTER`) and ownership checks
- Pet listings with status, filters, sort whitelists, and stable 0-based paging (`PageResponse`)
- Adoption applications, review, home visits, approval, and rejection
- One approved adoption per pet (enforced via optimistic locking)
- Adoption certificates
- Vet appointments with double-booking and pet-ownership checks
- Visit records and vaccination records
- Vaccination schedules by species
- Daily reminder job for vaccinations due within 7 days
- Adoption statistics

## Project structure

The codebase is organised by layer under `com.petportal` so controllers, services, repositories, domain models, security, and supporting components are separated by responsibility (see [docs/CODING_STANDARDS.md](docs/CODING_STANDARDS.md)).

```
src/main/java/com/petportal/
├── PetPortalApplication.java
├── controller  REST controllers (auth, pets, adoptions, clinic, vaccinations, reports, users)
├── service     transactional business services, ownership checks, and pagination/sort validation
├── repository  Spring Data JPA repositories
├── model       JPA entities, domain value types, enums, and converters
├── dto         Bean-Validated Java records, PageResponse, and OpenAPI @Schema metadata
├── security    JwtService, JwtAuthenticationFilter, and AuthenticatedUser principal
├── config      SecurityConfig and JwtProperties
├── factory     pet profile factory
├── strategy    species-specific vaccination schedule strategies
├── job         scheduled reminder job
├── common      OpenAPI setup, GlobalExceptionHandler (RFC 9457 ProblemDetail), and CorrelationIdFilter
└── seed        sample data and dev user seeders for the dev profile
```

## Getting started

### Prerequisites

- Docker Desktop (or Docker with Compose)
- Java 21 and Maven, only if you run the app without Docker (with local PostgreSQL 16)

### 1. Create your environment file

```bash
cp .env.example .env
```

On Windows, use `copy .env.example .env`. Open `.env` and set `DB_PASSWORD`, `JWT_SECRET` (at least 32 characters), and `DEV_SEED_PASSWORD`.

### 2. Start the stack

```bash
docker compose up --build
```

### 3. Open the app

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health check: http://localhost:8080/actuator/health

The `dev` profile loads sample shelters, vets, four pets (`Bruno`, `Coco`, `Luna`, `Milo`), and four seeded `.local` accounts using `DEV_SEED_PASSWORD`.

To reset the database and reload the sample data:

```bash
docker compose down -v
docker compose up --build
```

### Running without Docker for the app

Start PostgreSQL (for example via Docker `docker compose up -d db` or the local Windows service), then run the app with Maven:

```bash
mvn spring-boot:run
```

On Windows, run `start.bat`. It loads `.env`, verifies PostgreSQL 16, and starts the Spring Boot app.

## Running tests & quality checks

```bash
mvn -B verify
```

This compiles, runs unit, parameterized, `@WebMvcTest`, ArchUnit (`LayerRulesTest`), and H2 integration tests, generates the JaCoCo report (`target/site/jacoco/index.html`), and enforces the 70% minimum line-coverage gate on `com.petportal.service.*`.

To run SonarQube analysis after starting SonarQube (`docker run -d --name sonarqube -p 9000:9000 sonarqube:community`) and creating project `pet-portal`:

```bash
mvn -B sonar:sonar -Dsonar.projectKey=pet-portal -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_TOKEN>
```

## Configuration

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `DB_PASSWORD` | Yes | None | PostgreSQL password |
| `JWT_SECRET` | Yes | None | HMAC-SHA256 signing key (minimum 32 characters; mapped in `application-dev.yml` with no default) |
| `DEV_SEED_PASSWORD` | Yes (`dev` profile) | None | Password applied by `UserSeeder` when seeding `.local` development accounts |
| `CORS_ALLOWED_ORIGIN` | No | `http://localhost:5173` | Frontend origin allowed by CORS |

Never commit `.env`. `.env` and `.env.*` (except `.env.example`) are ignored via `.gitignore`.

## Seeded development accounts (`dev` profile)

When the `dev` profile starts, `UserSeeder` creates four `.local` users with passwords encoded via BCrypt from `DEV_SEED_PASSWORD` (no real passwords are stored or logged):

| Email | Role | Linked profile |
|---|---|---|
| `admin@petportal.local` | `ADMIN` | Full access across all administrative and reporting endpoints |
| `staff@petportal.local` | `SHELTER_STAFF` | Linked to the first seeded shelter |
| `vet@petportal.local` | `VETERINARIAN` | Linked to the first seeded vet |
| `adopter@petportal.local` | `ADOPTER` | Linked `Owner` profile |

## Roles and access matrix

Protected endpoints require `Authorization: Bearer <accessToken>` obtained from `/api/v1/auth/login` or `/api/v1/auth/refresh`. Identity and ownership come from the authenticated `AuthenticatedUser` principal—never from request body user or owner IDs.

| Endpoints | Allowed roles / access | Notes |
|---|---|---|
| `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh` | Public | Register always creates an `ADOPTER` + linked `Owner` |
| `POST /api/v1/auth/logout`, `GET /api/v1/auth/me` | Authenticated (any role) | Logout revokes a refresh token (`204`); `/me` returns caller profile |
| `GET /api/v1/pets`, `GET /api/v1/pets/{id}`, `GET /actuator/health`, Swagger / `/v3/api-docs` | Public | `GET /api/v1/pets` supports `page`, `size` (default `20`, max `100`), and `sort` (`name`, `species`, `birthDate`) |
| `POST /api/v1/pets`, `PUT /api/v1/pets/{id}`, `PATCH /api/v1/pets/{id}`, `DELETE /api/v1/pets/{id}` | `ADMIN`, `SHELTER_STAFF` | Pet listing management |
| `POST /api/v1/adoptions` | `ADOPTER` | Uses the caller's linked `Owner` (`petId` + `homeDescription`) |
| `GET /api/v1/adoptions`, `POST /api/v1/adoptions/{id}/review`, `POST /api/v1/adoptions/{id}/home-visits`, `POST /api/v1/adoptions/{id}/approve`, `POST /api/v1/adoptions/{id}/reject` | `ADMIN`, `SHELTER_STAFF` | List supports `sort` (`createdAt`, `status`) |
| `GET /api/v1/adoptions/{id}`, `GET /api/v1/adoptions/{id}/certificate` | `ADMIN`, `SHELTER_STAFF`, or owning `ADOPTER` | Other adopters receive `403 Forbidden` |
| `POST /api/v1/appointments` | `ADOPTER` | Pet must belong to caller's `Owner` (`403` otherwise) |
| `PUT /api/v1/appointments/{id}`, `DELETE /api/v1/appointments/{id}` | `ADMIN`, or owning `ADOPTER` | Reschedule or cancel appointment |
| `POST /api/v1/pets/{petId}/visits` | `VETERINARIAN`, `ADMIN` | Append visit notes (`201`) |
| `GET /api/v1/pets/{petId}/visits`, `GET /api/v1/pets/{petId}/visits/page` | Authenticated (`VETERINARIAN`, `ADMIN`, `SHELTER_STAFF`, or owning `ADOPTER`) | `visits/page` supports `sort` (`visitedAt`) |
| `POST /api/v1/pets/{petId}/vaccinations`, `PUT /api/v1/pets/{petId}/vaccinations/{id}`, `DELETE /api/v1/pets/{petId}/vaccinations/{id}` | `VETERINARIAN`, `ADMIN` | `nextDueOn` must be on or after `administeredOn` |
| `GET /api/v1/pets/{petId}/vaccination-schedule` | Authenticated (any role) | Returns planned species protocol |
| `GET /api/v1/reports/adoptions/summary` | `ADMIN` | Aggregated adoption counts |
| `GET /api/v1/users`, `POST /api/v1/users`, `GET /api/v1/users/{id}`, `PUT /api/v1/users/{id}`, `PATCH /api/v1/users/{id}`, `DELETE /api/v1/users/{id}` | `ADMIN` | User directory management |

Errors are returned via `GlobalExceptionHandler` (and `SecurityConfig` for pre-MVC `401`/`403`) in RFC 9457 `ProblemDetail` JSON (`application/problem+json`).

## Authenticated demo script

The end-to-end adoption flow below registers an adopter, submits an application as that adopter, processes the workflow as `SHELTER_STAFF`, and fetches the adoption certificate as the adopter again (Bash + `jq`):

```bash
BASE_URL="http://localhost:8080"
ADOPTER_EMAIL="meera.demo@example.com"
ADOPTER_PASSWORD="StrongPass1"

# 1. Register a new adopter
curl -sS -X POST "$BASE_URL/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADOPTER_EMAIL\",\"password\":\"$ADOPTER_PASSWORD\",\"fullName\":\"Meera Nair\",\"phone\":\"+91 98765 43210\"}"

# 2. Log in as the adopter
ADOPTER_TOKEN=$(curl -sS -X POST "$BASE_URL/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADOPTER_EMAIL\",\"password\":\"$ADOPTER_PASSWORD\"}" | jq -r '.accessToken')

# 3. Submit an adoption application for Pet 1 (applicant derived from token)
APP_ID=$(curl -sS -X POST "$BASE_URL/api/v1/adoptions" \
  -H "Authorization: Bearer $ADOPTER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"petId":1,"homeDescription":"Fenced garden and family at home"}' | jq -r '.id')

# 4. Log in as SHELTER_STAFF (set STAFF_PASSWORD from your .env DEV_SEED_PASSWORD)
STAFF_TOKEN=$(curl -sS -X POST "$BASE_URL/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"staff@petportal.local\",\"password\":\"$STAFF_PASSWORD\"}" | jq -r '.accessToken')

# 5. Start review, schedule home visit, and approve
curl -sS -X POST "$BASE_URL/api/v1/adoptions/$APP_ID/review" \
  -H "Authorization: Bearer $STAFF_TOKEN"

curl -sS -X POST "$BASE_URL/api/v1/adoptions/$APP_ID/home-visits" \
  -H "Authorization: Bearer $STAFF_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"scheduledAt":"2027-01-05T10:00:00Z"}'

curl -sS -X POST "$BASE_URL/api/v1/adoptions/$APP_ID/approve" \
  -H "Authorization: Bearer $STAFF_TOKEN"

# 6. Log in as the adopter again and read the adoption certificate
ADOPTER_TOKEN=$(curl -sS -X POST "$BASE_URL/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADOPTER_EMAIL\",\"password\":\"$ADOPTER_PASSWORD\"}" | jq -r '.accessToken')

curl -sS "$BASE_URL/api/v1/adoptions/$APP_ID/certificate" \
  -H "Authorization: Bearer $ADOPTER_TOKEN"
```
