-- A. Create VIEW displaying Student name, Course name, Enrollment date, and Payment status
CREATE OR REPLACE VIEW student_course_payment_view AS
SELECT s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'NOT PAID') AS payment_status
FROM enrollment e
INNER JOIN student s ON e.student_id = s.student_id
INNER JOIN course  c ON e.course_id = c.course_id
LEFT JOIN  payment p ON e.enrollment_id = p.enrollment_id;

-- Verify the view output
SELECT student_name,
       course_name,
       enrollment_date,
       payment_status
FROM student_course_payment_view
ORDER BY enrollment_date, student_name;

-- B. Create INDEX to speed up student enrollment lookups
CREATE INDEX IF NOT EXISTS idx_enrollment_student_id
    ON enrollment (student_id);

-- Verify the index works on a student enrollment query
EXPLAIN
SELECT enrollment_id, student_id, course_id, enrollment_date, status
FROM enrollment
WHERE student_id = 1;
