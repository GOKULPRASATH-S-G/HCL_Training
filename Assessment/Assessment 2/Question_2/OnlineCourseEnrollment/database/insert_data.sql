
-- 1. Insert 12 Students (student_id 1..12)
INSERT INTO student (student_name, department, email, admission_date) VALUES
('Arun Kumar',      'Computer Science',        'arun.kumar@college.edu',      '2025-07-10'),
('Priya Nair',      'Computer Science',        'priya.nair@college.edu',      '2025-07-11'),
('Karthik Raja',    'Computer Science',        'karthik.raja@college.edu',    '2025-07-12'),
('Sneha Iyer',      'Information Technology',  'sneha.iyer@college.edu',      '2025-07-14'),
('Rohan Verma',     'Information Technology',  'rohan.verma@college.edu',     '2025-07-15'),
('Divya Menon',     'Information Technology',  'divya.menon@college.edu',     '2025-07-16'),
('Vikram Patel',    'Artificial Intelligence', 'vikram.patel@college.edu',    '2025-07-18'),
('Ananya Rao',      'Artificial Intelligence', 'ananya.rao@college.edu',      '2025-07-19'),
('Siddharth Joshi', 'Artificial Intelligence', 'siddharth.joshi@college.edu', '2025-07-20'),
('Meera Krishnan',  'Electronics',             'meera.krishnan@college.edu',  '2025-07-22'),
('Aditya Sharma',   'Electronics',             'aditya.sharma@college.edu',   '2025-07-23'),
('Kavya Reddy',     'Electronics',             'kavya.reddy@college.edu',     '2025-07-25');

-- 2. Insert 6 Courses (course_id 1..6)
INSERT INTO course (course_name, category, course_fee) VALUES
('Core Java & Spring Boot',            'Backend Development', 15000.00),
('PostgreSQL Database Mastery',        'Database',             8500.00),
('Data Structures & Algorithms',       'Computer Science',    12000.00),
('Machine Learning Foundations',       'AI & Data Science',   25000.00),
('Git & GitHub Essentials',            'DevOps & Tools',       3500.00),
('Cloud & Microservices Architecture', 'Cloud Computing',     18000.00);

-- 3. Insert 19 Enrollments (enrollment_id 1..19)
-- Note: Student 12 (Kavya Reddy) intentionally has zero enrollments.
-- Course 1 has 5 enrollments; Course 2 has 4 enrollments (for HAVING > 3).
INSERT INTO enrollment (student_id, course_id, enrollment_date, status) VALUES
(1,  1, '2026-11-01', 'ENROLLED'),
(1,  2, '2026-11-02', 'ENROLLED'),
(1,  3, '2026-11-03', 'COMPLETED'),
(2,  1, '2026-11-04', 'ENROLLED'),
(2,  2, '2026-11-05', 'ENROLLED'),
(3,  1, '2026-11-06', 'ENROLLED'),
(4,  1, '2026-11-07', 'COMPLETED'),
(4,  4, '2026-11-08', 'ENROLLED'),
(5,  2, '2026-11-09', 'ENROLLED'),
(5,  5, '2026-11-10', 'COMPLETED'),
(6,  3, '2026-11-11', 'ENROLLED'),
(7,  1, '2026-11-12', 'COMPLETED'),
(7,  3, '2026-11-13', 'ENROLLED'),
(7,  4, '2026-11-14', 'ENROLLED'),
(8,  4, '2026-11-15', 'ENROLLED'),
(8,  6, '2026-11-16', 'ENROLLED'),
(9,  6, '2026-11-17', 'ENROLLED'),
(10, 2, '2026-11-18', 'ENROLLED'),
(11, 5, '2026-11-19', 'ENROLLED');

-- 4. Insert 17 Corresponding Payment Records
-- Enrollments 18 and 19 intentionally have NO payment record yet (unpaid).
-- Total SUCCESS payments = 12 rows totaling 173000.00
INSERT INTO payment (enrollment_id, amount, payment_date, payment_status) VALUES
(1,  15000.00, '2026-11-01', 'SUCCESS'),
(2,   8500.00, '2026-11-02', 'SUCCESS'),
(3,  12000.00, '2026-11-03', 'SUCCESS'),
(4,  15000.00, '2026-11-04', 'SUCCESS'),
(5,   8500.00, '2026-11-05', 'PENDING'),
(6,  15000.00, '2026-11-06', 'SUCCESS'),
(7,  15000.00, '2026-11-07', 'SUCCESS'),
(8,  25000.00, '2026-11-08', 'SUCCESS'),
(9,   8500.00, '2026-11-09', 'FAILED'),
(10,  3500.00, '2026-11-10', 'SUCCESS'),
(11, 12000.00, '2026-11-11', 'SUCCESS'),
(12, 15000.00, '2026-11-12', 'SUCCESS'),
(13, 12000.00, '2026-11-13', 'SUCCESS'),
(14, 25000.00, '2026-11-14', 'PENDING'),
(15, 25000.00, '2026-11-15', 'SUCCESS'),
(16, 18000.00, '2026-11-16', 'FAILED'),
(17, 18000.00, '2026-11-17', 'PENDING');
