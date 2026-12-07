-- 1.WHERE filtering: Find all available pets that are vaccinated
SELECT pet_id, name, species, breed, age, adoption_fee
FROM pets
WHERE adoption_status = 'AVAILABLE'
  AND is_vaccinated = TRUE;

-- 2. IN operator: Find pets whose species is either 'Rabbit' or 'Bird'
SELECT pet_id, name, species, breed, adoption_fee
FROM pets
WHERE species IN ('Rabbit', 'Bird');

-- 3. IN operator on adopters: Find verified adopters from Chennai, Bengaluru, or Pune
SELECT adopter_id, full_name, email, city
FROM adopters
WHERE city IN ('Chennai', 'Bengaluru', 'Pune')
  AND is_verified = TRUE;

-- 4. BETWEEN operator (numeric): Find pets aged between 1 and 3 years with fee between 1000 and 2200
SELECT pet_id, name, species, age, adoption_fee
FROM pets
WHERE age BETWEEN 1 AND 3
  AND adoption_fee BETWEEN 1000.00 AND 2200.00;

-- 5. BETWEEN operator (dates): Find pets admitted during October 2026
SELECT pet_id, name, species, intake_date
FROM pets
WHERE intake_date BETWEEN '2026-10-01' AND '2026-10-31';

-- 6. LIKE operator: Pattern matching on pet names, breeds, and vet names
SELECT pet_id, name, species, breed
FROM pets
WHERE name LIKE 'B%'
   OR breed LIKE '%Retriever%';

SELECT appointment_id, pet_id, vet_name, visit_reason, appointment_datetime
FROM appointments
WHERE vet_name LIKE 'Dr. A%';

-- 7. IS NULL / IS NOT NULL: Find shelter pets without an owner yet
SELECT pet_id, name, species, adoption_status, owner_name
FROM pets
WHERE owner_name IS NULL;

-- Find appointments where clinical notes have not been entered yet
SELECT appointment_id, pet_id, vet_name, visit_reason, is_completed, notes
FROM appointments
WHERE notes IS NULL;

-- 8. ORDER BY and LIMIT: Top 5 most affordable available pets
SELECT pet_id, name, species, breed, adoption_fee
FROM pets
WHERE adoption_status = 'AVAILABLE'
ORDER BY adoption_fee ASC, name ASC
LIMIT 5;

-- Latest 5 scheduled (incomplete) appointments ordered by appointment date/time
SELECT appointment_id, pet_id, vet_name, visit_reason, appointment_datetime
FROM appointments
WHERE is_completed = FALSE
ORDER BY appointment_datetime ASC
LIMIT 5;

-- 9. UPDATE with WHERE
UPDATE pets
SET is_vaccinated = TRUE
WHERE pet_id = 107;

UPDATE appointments
SET is_completed = TRUE,
    notes = 'Completed booster checkup'
WHERE appointment_id = 316;

-- 10. DELETE with WHERE
DELETE FROM appointments
WHERE appointment_id = 320;
