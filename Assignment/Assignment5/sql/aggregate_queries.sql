-- 1. Course-wise report with student count and average marks
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_students,
    AVG(e.marks) AS average_marks
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name;

-- 2. Display courses with an average mark above 80
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_students,
    AVG(e.marks) AS average_marks
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING AVG(e.marks) > 80;