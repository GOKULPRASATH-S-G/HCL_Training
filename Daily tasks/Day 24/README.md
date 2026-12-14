# Day 24 – Assessment 2 SQL Checkpoint: Pet Adoption & Veterinary Clinic Portal

## Objective
Design, populate, query, and validate a normalized (**3NF**) **PostgreSQL 16** database for the **Pet Adoption & Veterinary Clinic Portal**, preserving all business rules from the Core Java domain model (`Project/`).

## Concepts Covered
- Relational database design & Third Normal Form (**3NF**)
- PostgreSQL `GENERATED ALWAYS AS IDENTITY` primary keys
- Referential integrity (`FOREIGN KEY` with `ON DELETE CASCADE` / `RESTRICT` and `ON UPDATE CASCADE`)
- `NOT NULL`, `UNIQUE`, `CHECK`, and partial `UNIQUE INDEX` business-rule constraints
- Performance indexing and `EXPLAIN` query plans
- Database `VIEW` with `STRING_AGG`
- Multi-table `INNER JOIN`, `LEFT JOIN`, `GROUP BY`, `HAVING`, `FILTER`, aggregates (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`), `BETWEEN`, `IN`, `LIKE`, and subqueries
- PostgreSQL transactions (`BEGIN`, `COMMIT`, `ROLLBACK`), ACID properties, and isolation levels (`READ COMMITTED`, `REPEATABLE READ`, `SERIALIZABLE`)

## Features
1. **5 Normalized Tables:** `pet`, `pet_trait`, `adopter`, `adoption_application`, `home_visit`.
2. **Realistic Seed Data:** ≥ 20 rows per main table (22 pets, 48 traits, 22 adopters, 24 adoption applications across all 5 statuses, 20 home visits across all 3 statuses).
3. **10 Business Queries + Practice Queries:** Covers available pets, breed/species filtering, adopter applications, multi-application pets, adoption status totals, unpaid/unvisited checks, and view-based trait display.
4. **Transaction Workflows:** Atomic adoption approval (`COMMIT`) and tentative update reversal (`ROLLBACK`).
5. **AI SQL Review:** Documents flaws caught in AI-generated SQL drafts and their PostgreSQL 16 fixes.

## Technologies
- **PostgreSQL 16**
- **pgAdmin 4**
- **SQL** (DDL, DML, DQL, TCL)

## Project Files
```text
Day 24 - SQL Assessment/
├── schema.sql          # 3NF DDL: 5 tables, constraints, partial unique indexes, 4 indexes, 1 view
├── seed.sql            # Realistic sample data (>= 20 rows per main table)
├── queries.sql         # 10 business queries + aggregate/filtering/EXPLAIN practice queries
├── transactions.sql    # COMMIT & ROLLBACK adoption workflows + ACID & isolation level notes
├── AI-VALIDATION.md    # AI-generated SQL review, flaws, fixes, and validation notes
└── README.md           # Project overview and execution instructions
```

## Database Execution Order (pgAdmin 4)
1. Create a fresh PostgreSQL test database (e.g., `pet_adoption_portal`) in **pgAdmin 4** and open **Query Tool** on it.
2. Execute [`schema.sql`](schema.sql) to create all 5 tables, constraints, indexes, and `available_pets_with_traits_view`.
3. Execute [`seed.sql`](seed.sql) to populate sample records in foreign-key dependency order.
4. Execute [`queries.sql`](queries.sql) to run the 10 business questions, practice queries, and `EXPLAIN` checks.
5. Execute [`transactions.sql`](transactions.sql) to test the `COMMIT` adoption workflow and `ROLLBACK` demonstration. *(Note: Example 1 commits `P001` Bruno as `ADOPTED`; re-run `schema.sql` + `seed.sql` anytime to reset to the initial seed state.)*
