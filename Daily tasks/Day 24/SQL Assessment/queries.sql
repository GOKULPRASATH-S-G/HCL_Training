-- 1. Retrieve all pets currently available for adoption.
SELECT p.pet_id,
       p.pet_code,
       p.pet_name,
       p.species,
       p.breed,
       p.age_years,
       p.gender,
       p.adoption_fee,
       p.intake_date
FROM pet p
WHERE p.adoption_status = 'AVAILABLE'
ORDER BY p.pet_name ASC, p.pet_id ASC;

-- 2. Find pets belonging to a particular species or breed using WHERE, IN and LIKE.
SELECT p.pet_id,
       p.pet_code,
       p.pet_name,
       p.species,
       p.breed,
       p.adoption_status
FROM pet p
WHERE p.species IN ('Dog', 'Cat')
  AND (p.breed LIKE '%Retriever%' OR p.breed LIKE 'Lab%' OR p.breed LIKE '%Persian%')
ORDER BY p.species ASC, p.pet_name ASC;

-- 3. Display adopter details along with their adoption applications using INNER JOIN.
SELECT a.adopter_id,
       a.adopter_code,
       a.full_name,
       a.email,
       a.city,
       aa.application_code,
       p.pet_name,
       aa.application_date,
       aa.status AS application_status
FROM adopter a
INNER JOIN adoption_application aa ON a.adopter_id = aa.adopter_id
INNER JOIN pet p                   ON aa.pet_id = p.pet_id
ORDER BY a.adopter_id ASC, aa.application_date ASC;

-- 4. Display all adopters, including adopters who have not submitted any applications, using LEFT JOIN.
SELECT a.adopter_id,
       a.adopter_code,
       a.full_name,
       a.city,
       aa.application_code,
       aa.application_date,
       aa.status AS application_status
FROM adopter a
LEFT JOIN adoption_application aa ON a.adopter_id = aa.adopter_id
ORDER BY a.adopter_id ASC, aa.application_date ASC;

-- 5. Find pets with more than one adoption application using GROUP BY and HAVING.
SELECT p.pet_id,
       p.pet_code,
       p.pet_name,
       p.species,
       p.adoption_status,
       COUNT(aa.application_id) AS total_applications
FROM pet p
INNER JOIN adoption_application aa ON p.pet_id = aa.pet_id
GROUP BY p.pet_id, p.pet_code, p.pet_name, p.species, p.adoption_status
HAVING COUNT(aa.application_id) > 1
ORDER BY total_applications DESC, p.pet_id ASC;

-- 6. Calculate the total number of pets grouped by their adoption status.
SELECT p.adoption_status,
       COUNT(*) AS total_pets
FROM pet p
GROUP BY p.adoption_status
ORDER BY p.adoption_status ASC;

-- 7. Calculate the number of approved adoption applications for each pet.
SELECT p.pet_id,
       p.pet_code,
       p.pet_name,
       p.species,
       COUNT(aa.application_id) FILTER (WHERE aa.status = 'APPROVED') AS approved_applications
FROM pet p
LEFT JOIN adoption_application aa ON p.pet_id = aa.pet_id
GROUP BY p.pet_id, p.pet_code, p.pet_name, p.species
ORDER BY approved_applications DESC, p.pet_id ASC;

-- 8. Display adopters who have approved adoption applications but no completed home visit.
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

-- 9. Calculate adoption statistics, including total applications and approval counts.
SELECT COUNT(*)                                                     AS total_applications,
       COUNT(*) FILTER (WHERE status = 'APPROVED')                  AS approved_count,
       COUNT(*) FILTER (WHERE status = 'SUBMITTED')                 AS submitted_count,
       COUNT(*) FILTER (WHERE status = 'UNDER_REVIEW')              AS under_review_count,
       COUNT(*) FILTER (WHERE status = 'REJECTED')                  AS rejected_count,
       COUNT(*) FILTER (WHERE status = 'CANCELLED')                 AS cancelled_count,
       ROUND(
           100.0 * COUNT(*) FILTER (WHERE status = 'APPROVED') / NULLIF(COUNT(*), 0),
           2
       )                                                            AS approval_rate_percent
FROM adoption_application;

-- 10. Display available pets and their traits using the database view.
SELECT pet_id,
       pet_code,
       pet_name,
       species,
       breed,
       age_years,
       adoption_fee,
       traits
FROM available_pets_with_traits_view
ORDER BY pet_name ASC;

-- ============================================================================
-- PART B: ADDITIONAL PRACTICE QUERIES & INDEX VERIFICATION
-- ============================================================================

-- P1. Aggregate Functions: COUNT(), SUM(), AVG(), MIN(), MAX() on adoption fees
SELECT p.species,
       COUNT(*)                    AS pet_count,
       SUM(p.adoption_fee)         AS total_potential_fees,
       ROUND(AVG(p.adoption_fee), 2) AS avg_adoption_fee,
       MIN(p.adoption_fee)         AS min_adoption_fee,
       MAX(p.adoption_fee)         AS max_adoption_fee
FROM pet p
GROUP BY p.species
ORDER BY pet_count DESC, p.species ASC;

-- P2. ORDER BY and LIMIT: Top 5 youngest available pets (tie-break by lowest fee)
SELECT p.pet_code,
       p.pet_name,
       p.species,
       p.breed,
       p.age_years,
       p.adoption_fee
FROM pet p
WHERE p.adoption_status = 'AVAILABLE'
ORDER BY p.age_years ASC, p.adoption_fee ASC, p.pet_id ASC
LIMIT 5;

-- P3. BETWEEN: Available pets with adoption fee between Rs. 1,500 and Rs. 2,500
SELECT p.pet_code,
       p.pet_name,
       p.species,
       p.adoption_fee
FROM pet p
WHERE p.adoption_status = 'AVAILABLE'
  AND p.adoption_fee BETWEEN 1500.00 AND 2500.00
ORDER BY p.adoption_fee ASC;

-- P4. IN and LIKE: Adopters from Chennai or Bengaluru whose email ends with @example.com
SELECT a.adopter_code,
       a.full_name,
       a.city,
       a.email
FROM adopter a
WHERE a.city IN ('Chennai', 'Bengaluru')
  AND a.email LIKE '%@example.com'
ORDER BY a.city ASC, a.full_name ASC;

-- P5. Subquery: Find adopters who applied for 'Dog' species pets
SELECT a.adopter_id,
       a.adopter_code,
       a.full_name,
       a.city
FROM adopter a
WHERE a.adopter_id IN (
    SELECT aa.adopter_id
    FROM adoption_application aa
    INNER JOIN pet p ON aa.pet_id = p.pet_id
    WHERE p.species = 'Dog'
)
ORDER BY a.adopter_id ASC;

-- P6. EXPLAIN Queries to Demonstrate Index Usage
-- Uses idx_pet_status_species on larger datasets
EXPLAIN
SELECT pet_id, pet_code, pet_name, breed
FROM pet
WHERE adoption_status = 'AVAILABLE'
  AND species = 'Dog';

-- Uses idx_application_adopter_id when filtering applications by adopter
EXPLAIN
SELECT application_id, application_code, pet_id, status
FROM adoption_application
WHERE adopter_id = 1;
