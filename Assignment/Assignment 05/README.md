# Assignment 5 – SQL and Database

## Overview

This assignment demonstrates relational database design and SQL operations using PostgreSQL.

The database manages students, courses, and their enrollments. It demonstrates table creation, data insertion, filtering, joins, aggregate functions, and transaction management.

## Technology Used

- Database: PostgreSQL
- Database Tool: pgAdmin 4
- Database Name: `assignment5_db`
- Query Language: SQL

## Database Structure

Three tables are created:

### 1. Student
Stores student information.

- `student_id` – Primary key
- `student_name` – Student name
- `email` – Unique email address
- `department` – Department name
- `age` – Student age

### 2. Course
Stores course information.

- `course_id` – Primary key
- `course_name` – Course name
- `credits` – Course credits

### 3. Enrollment
Connects students and courses.

- `enrollment_id` – Primary key
- `student_id` – Foreign key referencing Student
- `course_id` – Foreign key referencing Course
- `marks` – Student marks
- `enrollment_date` – Enrollment date

The combination of `student_id` and `course_id` is unique to prevent duplicate enrollment records.

## Tasks Completed

1. Designed Student, Course, and Enrollment tables with primary keys and foreign-key relationships.
2. Inserted at least 10 student records and 5 course records.
3. Created SELECT queries using WHERE, IN, BETWEEN, and LIKE.
4. Implemented INNER JOIN and LEFT JOIN queries to display student-course information.
5. Used GROUP BY, HAVING, COUNT, and AVG to generate course-wise reports.
6. Demonstrated COMMIT and ROLLBACK using database transactions.

## Database Normalization

Normalization organizes database information to reduce duplication and maintain data consistency.

- **First Normal Form (1NF):** Each column contains atomic values, and each record is uniquely identified.
- **Second Normal Form (2NF):** Non-key attributes depend on the complete primary key. The tables use separate primary keys, and enrollment connects students and courses.
- **Third Normal Form (3NF):** Non-key attributes depend only on the primary key, avoiding unnecessary dependencies between non-key columns.

Separating Student, Course, and Enrollment information helps reduce data duplication.

## Transaction Management

Transactions help maintain database consistency.

- **BEGIN:** Starts a transaction.
- **COMMIT:** Permanently saves the changes.
- **ROLLBACK:** Cancels uncommitted changes.

In this assignment, COMMIT was demonstrated by updating a student's age and saving the change. ROLLBACK was demonstrated by making another update and undoing it.


## Conclusion

This assignment provided practical experience in relational database design, SQL queries, joins, aggregate functions, normalization, and transaction management using PostgreSQL.
