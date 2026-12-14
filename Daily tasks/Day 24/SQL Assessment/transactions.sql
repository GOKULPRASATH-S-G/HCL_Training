-- Pre-check state before transaction
SELECT pet_id, pet_code, pet_name, adoption_status
FROM pet
WHERE pet_code = 'P001';

SELECT application_id, application_code, adopter_id, status
FROM adoption_application
WHERE pet_id = (SELECT pet_id FROM pet WHERE pet_code = 'P001')
ORDER BY application_id;

BEGIN;

-- Step 1: Approve the selected application (APP009)
UPDATE adoption_application
SET status = 'APPROVED',
    review_notes = 'Approved after verified home visit'
WHERE application_code = 'APP009'
  AND status IN ('SUBMITTED', 'UNDER_REVIEW');

-- Step 2: Auto-reject other active (SUBMITTED / UNDER_REVIEW) applications for P001
UPDATE adoption_application
SET status = 'REJECTED',
    review_notes = 'Automatically rejected: Pet adopted via APP009'
WHERE pet_id = (SELECT pet_id FROM pet WHERE pet_code = 'P001')
  AND application_code <> 'APP009'
  AND status IN ('SUBMITTED', 'UNDER_REVIEW');

-- Step 3: Update the pet's status from AVAILABLE to ADOPTED
UPDATE pet
SET adoption_status = 'ADOPTED'
WHERE pet_code = 'P001'
  AND adoption_status = 'AVAILABLE';

-- Step 4: Insert a post-adoption follow-up home visit record
INSERT INTO home_visit (application_id, inspector_name, scheduled_at, visit_status, visit_notes)
SELECT application_id,
       'Sarah',
       TIMESTAMP '2026-11-15 10:00:00',
       'SCHEDULED',
       'Post-adoption 2-week wellness follow-up'
FROM adoption_application
WHERE application_code = 'APP009';

-- Make all four changes permanent together
COMMIT;

-- Verify committed state persists permanently
SELECT pet_id, pet_code, pet_name, adoption_status
FROM pet
WHERE pet_code = 'P001';

SELECT application_id, application_code, adopter_id, status, review_notes
FROM adoption_application
WHERE pet_id = (SELECT pet_id FROM pet WHERE pet_code = 'P001')
ORDER BY application_id;

-- ============================================================================
-- EXAMPLE 2: ROLLBACK — Undo Accidental or Invalid Changes
-- Scenario: Begin a transaction to mark pet P002 (Luna) as ADOPTED and approve
--           application APP011, then roll back because the lease verification
--           check failed. None of the updates are saved.
-- ============================================================================

-- Pre-check state before rollback demonstration
SELECT pet_code, pet_name, adoption_status
FROM pet
WHERE pet_code = 'P002';

SELECT application_code, status, review_notes
FROM adoption_application
WHERE application_code = 'APP011';

BEGIN;

-- Tentative update to pet status
UPDATE pet
SET adoption_status = 'ADOPTED'
WHERE pet_code = 'P002';

-- Tentative approval of application APP011
UPDATE adoption_application
SET status = 'APPROVED',
    review_notes = 'Tentative approval pending final check'
WHERE application_code = 'APP011';

-- Undo all changes made inside this transaction
ROLLBACK;

-- Verify both tables reverted completely to their original state
-- Expected: P002 remains AVAILABLE and APP011 remains UNDER_REVIEW
SELECT pet_code, pet_name, adoption_status
FROM pet
WHERE pet_code = 'P002';

SELECT application_code, status, review_notes
FROM adoption_application
WHERE application_code = 'APP011';

-- ============================================================================
-- ACID PROPERTIES EXPLAINED
-- ============================================================================
-- 1. Atomicity ("All or Nothing"):
--    A transaction is an indivisible unit of work. In Example 1, approving
--    APP009, rejecting competing applications, updating P001 to ADOPTED, and
--    inserting the follow-up home visit either all commit together or all abort.
--
-- 2. Consistency:
--    Every transaction moves the database from one valid state to another,
--    enforcing all PRIMARY KEY, FOREIGN KEY, NOT NULL, CHECK, and partial
--    UNIQUE INDEX rules (such as at most one APPROVED application per pet).
--
-- 3. Isolation:
--    Concurrent transactions do not corrupt each other's intermediate work.
--    For example, two staff members trying to approve different applications
--    for the same pet simultaneously cannot both succeed.
--
-- 4. Durability:
--    Once COMMIT succeeds, PostgreSQL writes the changes to its Write-Ahead
--    Log (WAL) on disk so committed adoption records survive power loss or crash.

-- ============================================================================
-- POSTGRESQL TRANSACTION ISOLATION LEVELS
-- ============================================================================
-- 1. READ COMMITTED (PostgreSQL default):
--    - Each SQL statement sees only data committed before that statement began.
--    - Prevents dirty reads; non-repeatable reads and phantom reads can occur
--      across separate statements within the same transaction.
--    - Example usage: SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
--
-- 2. REPEATABLE READ:
--    - Every statement in the transaction sees a consistent snapshot taken at
--      the start of the transaction (first query).
--    - Prevents dirty reads, non-repeatable reads, and phantom reads in
--      PostgreSQL's MVCC snapshot implementation. Throws serialization failure
--      if two transactions update the same row concurrently.
--    - Example usage: SET TRANSACTION ISOLATION LEVEL REPEATABLE READ;
--
-- 3. SERIALIZABLE:
--    - Strictest isolation level: guarantees results identical to executing
--      concurrent transactions one after another serially.
--    - Uses Serializable Snapshot Isolation (SSI) to detect read/write cycles
--      and aborts conflicting transactions cleanly so the app can retry.
--    - Example usage: SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
