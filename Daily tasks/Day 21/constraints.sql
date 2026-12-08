-- =====================================================
-- PART 1: CONSTRAINTS
-- =====================================================

CREATE TABLE departments_demo (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE employees_demo (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    salary DECIMAL(10,2) CHECK (salary > 0),
    department VARCHAR(50) DEFAULT 'General'
);

-- Insert valid records

INSERT INTO departments_demo VALUES
(1, 'IT'),
(2, 'HR'),
(3, 'Finance');

INSERT INTO employees_demo
(employee_id, employee_name, email, salary, department)
VALUES
(1, 'Arun', 'arun@gmail.com', 35000, 'IT'),
(2, 'Priya', 'priya@gmail.com', 40000, 'HR'),
(3, 'Karthik', 'karthik@gmail.com', 45000, 'Finance');

-- Demonstrate DEFAULT

INSERT INTO employees_demo
(employee_id, employee_name, email, salary)
VALUES
(4, 'Meena', 'meena@gmail.com', 32000);

-- View employee records

SELECT * FROM employees_demo;


-- =====================================================
-- PART 2: FOREIGN KEY AND ON DELETE RULES
-- =====================================================

-- ON DELETE CASCADE

CREATE TABLE departments_cascade (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50)
);

CREATE TABLE employees_cascade (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100),
    department_id INT REFERENCES departments_cascade(department_id)
    ON DELETE CASCADE
);

INSERT INTO departments_cascade VALUES (1, 'IT');

INSERT INTO employees_cascade VALUES
(101, 'Arun', 1),
(102, 'Priya', 1);

-- Delete department and its employees

DELETE FROM departments_cascade
WHERE department_id = 1;


-- ON DELETE SET NULL

CREATE TABLE departments_setnull (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50)
);

CREATE TABLE employees_setnull (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100),
    department_id INT REFERENCES departments_setnull(department_id)
    ON DELETE SET NULL
);

INSERT INTO departments_setnull VALUES (1, 'HR');

INSERT INTO employees_setnull VALUES
(201, 'Karthik', 1),
(202, 'Divya', 1);

DELETE FROM departments_setnull
WHERE department_id = 1;


-- ON DELETE RESTRICT

CREATE TABLE departments_restrict (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50)
);

CREATE TABLE employees_restrict (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100),
    department_id INT REFERENCES departments_restrict(department_id)
    ON DELETE RESTRICT
);

INSERT INTO departments_restrict VALUES (1, 'Finance');

INSERT INTO employees_restrict VALUES
(301, 'Rahul', 1),
(302, 'Sneha', 1);

-- This deletion should fail while employees reference the department.
-- Test separately after inserting the records.

-- DELETE FROM departments_restrict
-- WHERE department_id = 1;


-- =====================================================
-- PART 3: INDEXING
-- =====================================================

-- B-tree index (PostgreSQL default)

CREATE INDEX idx_employee_salary
ON employees_demo USING BTREE(salary);

-- Composite index

CREATE INDEX idx_employee_department_salary
ON employees_demo(department, salary);

-- Unique index demonstration on a separate column

CREATE TABLE employee_codes (
    code_id INT PRIMARY KEY,
    employee_code VARCHAR(20)
);

CREATE UNIQUE INDEX idx_employee_code
ON employee_codes(employee_code);

INSERT INTO employee_codes VALUES
(1, 'EMP101'),
(2, 'EMP102');

-- Query execution plan

EXPLAIN
SELECT *
FROM employees_demo
WHERE salary > 35000;

EXPLAIN ANALYZE
SELECT *
FROM employees_demo
WHERE salary > 35000;


-- =====================================================
-- PART 4: VIEWS
-- =====================================================

-- Employee reporting view

CREATE VIEW employee_report AS
SELECT
    employee_id,
    employee_name,
    department,
    salary
FROM employees_demo;

-- Retrieve data from view

SELECT * FROM employee_report;


-- IT employee view

CREATE VIEW it_employee_report AS
SELECT
    employee_id,
    employee_name,
    salary
FROM employees_demo
WHERE department = 'IT';

SELECT * FROM it_employee_report;

