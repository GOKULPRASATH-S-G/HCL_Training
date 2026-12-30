-- 1. WHERE: Display students from the Computer Science department
SELECT *
FROM Student
WHERE department = 'Computer Science';

-- 2. IN: Display students from selected departments
SELECT *
FROM Student
WHERE department IN ('Computer Science', 'Information Technology');

-- 3. BETWEEN: Display students whose age is between 21 and 22
SELECT *
FROM Student
WHERE age BETWEEN 21 AND 22;

-- 4. LIKE: Find students whose names start with 'A'
SELECT *
FROM Student
WHERE student_name LIKE 'A%';