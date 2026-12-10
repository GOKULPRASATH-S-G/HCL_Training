-- A. Retrieve students enrolled in multiple courses using INNER JOIN
SELECT s.student_id,
       s.student_name,
       s.department,
       COUNT(e.enrollment_id) AS total_courses_enrolled
FROM student s
INNER JOIN enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(e.enrollment_id) > 1
ORDER BY total_courses_enrolled DESC, s.student_id ASC;

-- B. Display all students, including those who have not enrolled in any course,
--    using LEFT JOIN (Kavya Reddy appears with NULL course details)
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.enrollment_date,
       e.status AS enrollment_status
FROM student s
LEFT JOIN enrollment e ON s.student_id = e.student_id
LEFT JOIN course c     ON e.course_id = c.course_id
ORDER BY s.student_id, e.enrollment_date;

-- C. Identify students enrolled in multiple courses using a subquery
SELECT student_id,
       student_name,
       department,
       email
FROM student
WHERE student_id IN (
    SELECT student_id
    FROM enrollment
    GROUP BY student_id
    HAVING COUNT(enrollment_id) > 1
)
ORDER BY student_id;
