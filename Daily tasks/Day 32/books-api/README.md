# Day 32 – Spring Data JPA Part 1

## Overview
This task focuses on integrating Spring Data JPA into a Spring Boot application to manage database operations using Java entities and repositories instead of in-memory storage.

## Topics Covered
- JPA and Hibernate fundamentals
- Entity creation and mapping
- `@Entity`, `@Id`, and `@GeneratedValue`
- Column mapping using `@Column`
- `JpaRepository`
- Repository query methods
- Derived query methods
- Custom queries using `@Query`
- JPQL and native SQL queries
- Database schema generation
- Flyway database migrations
- Difference between `ddl-auto` and database migrations

## Hands-on Task – Books API
- Connected the Books API to a MySQL database.
- Created a Book entity.
- Created a repository by extending `JpaRepository`.
- Implemented derived query methods such as `findByAuthorContainingIgnoreCase`.
- Implemented a custom query using `@Query`.
- Configured Flyway for database schema migrations.

## Project Task – Pet Adoption & Veterinary Clinic Portal
- Replaced in-memory storage in the first domain service with Spring Data JPA.
- Created JPA entities and repository interfaces.
- Configured database persistence.
- Added Flyway migration scripts to manage database schema changes.
- Used repositories to perform database operations.

## Deliverables
- JPA entity classes.
- Repository interfaces.
- Custom and derived query methods.
- Flyway migration scripts.
- Database integration implementation.

## Learning Outcomes
- Understand how Spring Data JPA simplifies database operations.
- Create and map Java classes to database tables.
- Perform CRUD operations using `JpaRepository`.
- Write derived and custom repository queries.
- Understand database schema management using Flyway.
- Store application data permanently instead of using in-memory storage.
