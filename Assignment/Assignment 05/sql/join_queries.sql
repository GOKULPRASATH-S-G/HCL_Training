-- 1. INNER JOIN: Display students and their enrolled courses
SELECT
    Student.student_name,
    Course.course_name,
    Enrollment.marks
FROM Enrollment
INNER JOIN Student
    ON Enrollment.student_id = Student.student_id
INNER JOIN Course
    ON Enrollment.course_id = Course.course_id;

-- 2. LEFT JOIN: Display all students and their course details
SELECT
    s.student_name,
    c.course_name,
    e.marks
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
LEFT JOIN Course c
    ON e.course_id = c.course_id;