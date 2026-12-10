-- A. Retrieve students belonging to a particular department using WHERE
SELECT student_id,
       student_name,
       department,
       email,
       admission_date
FROM student
WHERE department = 'Computer Science'
ORDER BY student_id;

-- B. Display courses with fees between Rs. 5,000 and Rs. 20,000 using BETWEEN
SELECT course_id,
       course_name,
       category,
       course_fee
FROM course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee ASC;
