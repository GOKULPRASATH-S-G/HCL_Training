# AI Validation & SQL Review – Day 24 Assessment

## Objective
Document how AI-assisted SQL drafts were reviewed, corrected, and aligned with **PostgreSQL 16** and the **Pet Adoption & Veterinary Clinic Portal** business rules.

---

## Case 1: Enforcing "One Approved Application Per Pet" at the Database Level

### AI-Generated Draft
```sql
CREATE TABLE adoption_application (
    application_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id         INT NOT NULL REFERENCES pet(pet_id),
    adopter_id     INT NOT NULL REFERENCES adopter(adopter_id),
    status         VARCHAR(20) NOT NULL,
    UNIQUE (pet_id, status)
);
```

### Problems Identified During Review
1. `UNIQUE (pet_id, status)` breaks legitimate workflows: it would allow **only one** `REJECTED` or `SUBMITTED` application per pet, blocking multiple adopters from applying for or being rejected for the same pet.
2. `status` lacked a `CHECK` constraint matching valid application lifecycle states.

### Corrected SQL (`schema.sql`)
```sql
CONSTRAINT chk_application_status CHECK (
    status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'CANCELLED')
)

CREATE UNIQUE INDEX uq_one_approved_app_per_pet
    ON adoption_application (pet_id)
    WHERE status = 'APPROVED';
```

### Why the Correction Was Necessary
A PostgreSQL **partial unique index** (`WHERE status = 'APPROVED'`) allows any number of `SUBMITTED`, `UNDER_REVIEW`, `REJECTED`, or `CANCELLED` applications per pet while strictly preventing multiple `APPROVED` applications for the same pet.

---

## Case 2: Preserving Unmatched Rows in `LEFT JOIN` & Zero-Count Queries

### AI-Generated Draft (Query 7 – Approved Applications Per Pet)
```sql
SELECT p.pet_name, COUNT(*) AS approved_applications
FROM pet p
LEFT JOIN adoption_application aa ON p.pet_id = aa.pet_id
WHERE aa.status = 'APPROVED'
GROUP BY p.pet_name;
```

### Problems Identified During Review
1. Filtering `WHERE aa.status = 'APPROVED'` on the outer `WHERE` clause discards all pets with `NULL` (zero applications) or only pending/rejected applications, silently turning the `LEFT JOIN` into an `INNER JOIN`.
2. `COUNT(*)` counts rows even if `aa.application_id` is `NULL`, which can miscount `0` as `1`.
3. Grouping solely by `p.pet_name` fails if two pets share a name; grouping by `p.pet_id` is required for unique identification.

### Corrected SQL (`queries.sql` – Query 7)
```sql
SELECT p.pet_id,
       p.pet_code,
       p.pet_name,
       p.species,
       COUNT(aa.application_id) FILTER (WHERE aa.status = 'APPROVED') AS approved_applications
FROM pet p
LEFT JOIN adoption_application aa ON p.pet_id = aa.pet_id
GROUP BY p.pet_id, p.pet_code, p.pet_name, p.species
ORDER BY approved_applications DESC, p.pet_id ASC;
```

### Why the Correction Was Necessary
Using PostgreSQL's `COUNT(aa.application_id) FILTER (WHERE aa.status = 'APPROVED')` keeps every pet in the result set and accurately returns `0` for pets without approved applications.

---

## Case 3: Approved Applications Without a Completed Home Visit

### AI-Generated Draft (Query 8)
```sql
SELECT a.full_name, aa.application_id
FROM adopter a
JOIN adoption_application aa ON a.adopter_id = aa.adopter_id
LEFT JOIN home_visit hv ON aa.application_id = hv.application_id
WHERE aa.status = 'APPROVED'
  AND hv.visit_status <> 'COMPLETED';
```

### Problems Identified During Review
1. `hv.visit_status <> 'COMPLETED'` evaluates to `UNKNOWN` when `hv.visit_status` is `NULL` (an application with **no** home visit rows at all would be wrongly excluded!).
2. If an application has one `CANCELLED` visit and one `COMPLETED` visit, the `CANCELLED` row still matches `hv.visit_status <> 'COMPLETED'` and produces a false positive.

### Corrected SQL (`queries.sql` – Query 8)
```sql
SELECT DISTINCT
       a.adopter_id,
       a.adopter_code,
       a.full_name,
       a.email,
       a.phone,
       aa.application_code,
       p.pet_name
FROM adopter a
INNER JOIN adoption_application aa ON a.adopter_id = aa.adopter_id
INNER JOIN pet p                   ON aa.pet_id = p.pet_id
WHERE aa.status = 'APPROVED'
  AND NOT EXISTS (
      SELECT 1
      FROM home_visit hv
      WHERE hv.application_id = aa.application_id
        AND hv.visit_status = 'COMPLETED'
  )
ORDER BY a.adopter_id ASC;
```

### Why the Correction Was Necessary
`NOT EXISTS` correctly checks whether **any** `COMPLETED` home visit exists for that approved application—handling both missing visits (`0` rows) and `SCHEDULED`/`CANCELLED` visits without false positives or duplicate rows.

---

## Validation Status (PostgreSQL 16 & pgAdmin 4)
- **Static Review Performed:** Verified all 5 scripts (`schema.sql`, `seed.sql`, `queries.sql`, `transactions.sql`, and this document) for PostgreSQL 16 syntax (`GENERATED ALWAYS AS IDENTITY`, partial unique indexes, `STRING_AGG`, `FILTER (WHERE ...)`, `NUMERIC(10,2)`, `TIMESTAMP`, `BEGIN`/`COMMIT`/`ROLLBACK`), strict `GROUP BY` and `SELECT DISTINCT ... ORDER BY` rules, 3NF normalization, and foreign-key ordering.
- **Live PostgreSQL Execution Status:** Not executed against a live PostgreSQL server during this session because no active database connection/credentials were configured in the environment. Run `schema.sql`, `seed.sql`, `queries.sql`, and `transactions.sql` sequentially in **pgAdmin 4** against a test database to confirm live query output and `EXPLAIN` plans.
