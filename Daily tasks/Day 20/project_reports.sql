-- =====================================================
-- REPORT 1: PETS WITH THEIR SHELTER DETAILS
-- Database: shelter_db
-- JOIN: INNER JOIN
-- =====================================================

SELECT
    p.id AS pet_id,
    p.name AS pet_name,
    p.species,
    p.breed,
    p.status AS pet_status,
    s.name AS shelter_name,
    s.city AS shelter_city
FROM pet p
INNER JOIN shelter s
    ON p.shelter_id = s.id
ORDER BY s.name, p.name;


-- =====================================================
-- REPORT 2: ADOPTION APPLICATION DETAILS
-- Database: shelter_db
-- JOIN: INNER JOIN
-- =====================================================

SELECT
    a.id AS application_id,
    p.name AS pet_name,
    p.species,
    s.name AS shelter_name,
    a.status AS application_status,
    a.submitted_at,
    a.reason
FROM adoption_application a
INNER JOIN pet p
    ON a.pet_id = p.id
INNER JOIN shelter s
    ON p.shelter_id = s.id
ORDER BY a.submitted_at DESC;


-- =====================================================
-- REPORT 3: HOME VISIT DETAILS
-- Database: shelter_db
-- JOIN: LEFT JOIN
-- =====================================================

SELECT
    h.id AS home_visit_id,
    h.application_id,
    p.name AS pet_name,
    a.status AS application_status,
    h.scheduled_date,
    h.status AS home_visit_status,
    h.address
FROM home_visit h
LEFT JOIN adoption_application a
    ON h.application_id = a.id
LEFT JOIN pet p
    ON a.pet_id = p.id
ORDER BY h.scheduled_date;


-- =====================================================
-- REPORT 4: VETERINARY APPOINTMENT REPORT
-- Database: clinic_db
-- JOIN: INNER JOIN
-- =====================================================

SELECT
    ap.id AS appointment_id,
    p.name AS pet_name,
    o.id AS owner_id,
    v.id AS veterinarian_id,
    v.specialization,
    ap.appointment_date,
    ap.reason,
    ap.status
FROM appointment ap
INNER JOIN pet p
    ON ap.pet_id = p.id
INNER JOIN owner o
    ON ap.owner_id = o.id
INNER JOIN vet v
    ON ap.vet_id = v.id
ORDER BY ap.appointment_date DESC;


-- =====================================================
-- REPORT 5: PET VACCINATION SUMMARY
-- Database: clinic_db
-- JOIN + GROUP BY + HAVING
-- =====================================================

SELECT
    v.pet_id,
    p.name AS pet_name,
    COUNT(v.id) AS total_vaccinations,
    COUNT(v.next_due_date) AS vaccinations_with_due_date
FROM vaccination v
INNER JOIN pet p
    ON v.pet_id = p.id
GROUP BY v.pet_id, p.name
HAVING COUNT(v.id) >= 1
ORDER BY total_vaccinations DESC;