# Database Management & Flyway Migrations

`pet-portal` uses **Flyway** (`src/main/resources/db/migration`) to manage the PostgreSQL schema, with Hibernate set to `spring.jpa.hibernate.ddl-auto: validate` in `src/main/resources/application.yml`.

- `V1__baseline.sql` creates all initial tables, primary/foreign keys, unique constraints, indexes, and check constraints.
- `spring.flyway.baseline-on-migrate: true` allows an already-populated dev database to adopt Flyway without wiping existing data.
- In the `test` profile (`src/test/resources/application.yml`), Flyway is disabled and tests run against in-memory H2 with `create-drop`.

## Resetting a Development Database

> Warning: Resetting drops all data in the development database. Back up anything you need first.

### Option A: Docker Compose

```bash
docker compose down -v
docker compose up -d db
```

Removing the `pgdata` volume (`-v`) destroys the container's data directory. On the next `docker compose up --build` (or `mvn spring-boot:run`), Flyway will apply `V1__baseline.sql` to the fresh database and `DevDataSeeder` will re-seed the demo data (`1` shelter, `1` vet, `4` pets).

### Option B: Local PostgreSQL 16 (`psql`)

Connect as a superuser or database owner and recreate the `public` schema (or drop and recreate the `petportal` database):

```sql
-- Connected to the petportal database as petportal (or postgres):
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
```

Then start the application (`mvn spring-boot:run` or `start.bat`) so Flyway recreates the schema from `db/migration` and `DevDataSeeder` seeds the development data.
