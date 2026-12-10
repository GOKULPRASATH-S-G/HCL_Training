-- ----------------------------------------------------------------------------
-- A. COMMIT Demonstration
-- Insert a new course inside a transaction, commit it, and verify it persists.
-- ----------------------------------------------------------------------------
BEGIN;

INSERT INTO course (course_name, category, course_fee)
VALUES ('Docker & Kubernetes Basics', 'DevOps & Tools', 9500.00);

COMMIT;

-- Verify that the committed course is permanently saved
SELECT course_id, course_name, category, course_fee
FROM course
WHERE course_name = 'Docker & Kubernetes Basics';

-- ----------------------------------------------------------------------------
-- B. ROLLBACK Demonstration
-- Attempt to update a course fee inside a transaction, roll it back, and verify
-- the original fee remains unchanged.
-- ----------------------------------------------------------------------------
BEGIN;

UPDATE course
SET course_fee = 99999.00
WHERE course_id = 1;

-- Inside the transaction (before rollback), course_fee would temporarily show 99999.00
ROLLBACK;

-- Verify that the rollback reverted the change and original fee (15000.00) is intact
SELECT course_id, course_name, course_fee
FROM course
WHERE course_id = 1;
