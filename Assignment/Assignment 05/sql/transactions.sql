-- 1. COMMIT: Save a database change permanently

BEGIN;

UPDATE Student
SET age = 25
WHERE student_id = 1;

SELECT * FROM Student
WHERE student_id = 1;

COMMIT;

-- Verify committed change
SELECT * FROM Student
WHERE student_id = 1;


-- 2. ROLLBACK: Undo a database change

BEGIN;

UPDATE Student
SET age = 30
WHERE student_id = 1;

-- Check the temporary change
SELECT * FROM Student
WHERE student_id = 1;

ROLLBACK;

-- Verify that the previous committed value is restored
SELECT * FROM Student
WHERE student_id = 1;