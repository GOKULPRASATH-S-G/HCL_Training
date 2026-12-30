INSERT INTO Student (student_name, email, department, age)
VALUES
('Adhvik Narayanan', 'adhvik.n@gmail.com', 'Computer Science', 21),
('Nivetha Krishnan', 'nivetha.k@gmail.com', 'Information Technology', 22),
('Rithik Balaji', 'rithik.b@gmail.com', 'Computer Science', 20),
('Harini Venkatesh', 'harini.v@gmail.com', 'Electronics', 21),
('Yashwanth Raj', 'yashwanth.r@gmail.com', 'Information Technology', 23),
('Tharun Prakash', 'tharun.p@gmail.com', 'Computer Science', 22),
('Kavya Srinivasan', 'kavya.s@gmail.com', 'Mechanical', 21),
('Dhanush Kumar', 'dhanush.k@gmail.com', 'Electronics', 20),
('Aadhira Mohan', 'aadhira.m@gmail.com', 'Information Technology', 22),
('Vishruth Anand', 'vishruth.a@gmail.com', 'Computer Science', 21);

-- Insert 5 course records
INSERT INTO Course (course_name, credits)
VALUES
('Java Programming', 4),
('Database Management', 3),
('Machine Learning', 4),
('Web Development', 3),
('Cloud Computing', 4);

-- Insert enrollment records
INSERT INTO Enrollment (student_id, course_id, marks)
VALUES
(1, 1, 85.50),
(1, 2, 78.00),
(2, 1, 90.00),
(2, 3, 88.00),
(3, 2, 76.50),
(3, 4, 82.00),
(4, 1, 67.00),
(4, 5, 91.00),
(5, 3, 73.50),
(6, 4, 86.00),
(7, 5, 80.00),
(8, 2, 89.50),
(9, 1, 72.00),
(10, 3, 95.00);