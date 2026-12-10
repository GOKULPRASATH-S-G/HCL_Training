# Online Course Enrollment and Analytics Management System

## Project Overview

The Online Course Enrollment and Analytics Management System is a PostgreSQL-based database application developed to manage student registrations, course details, enrollment records, and payment information.

The system uses relational database concepts and SQL queries to maintain data integrity, retrieve information, generate course-wise enrollment reports, and analyze payment records.

## Technologies Used

- PostgreSQL
- SQL
- pgAdmin 4
- Relational Database Management System (RDBMS)


## Database Tables

The database consists of four main tables:

| Table | Description |
|---|---|
| Student | Stores student details and admission information. |
| Course | Maintains course names, categories, and fees. |
| Enrollment | Stores student course enrollment records. |
| Payment | Maintains enrollment payment details and payment status. |

## Features Implemented

1. Database Design – Creates four relational tables with appropriate primary keys, foreign keys, UNIQUE and CHECK constraints.
2. Data Insertion – Inserts at least 10 student records, 5 course records, 15 enrollment records, and corresponding payment records.
3. Department Filtering – Retrieves students belonging to a particular department using WHERE.
4. Course Fee Filtering – Displays courses with fees between ₹5,000 and ₹20,000 using BETWEEN.
5. Student Enrollment Details – Retrieves students enrolled in multiple courses using INNER JOIN.
6. Complete Student Listing – Displays all students, including those without enrollments, using LEFT JOIN.
7. Course-wise Enrollment Report – Generates enrollment statistics using GROUP BY and COUNT().
8. Enrollment Analysis – Identifies courses having more than three enrollments using HAVING.
9. Revenue Calculation – Calculates total revenue from successful payments using SUM().
10. Database View – Creates a VIEW displaying student name, course name, enrollment date, and payment status.
11. Indexing – Creates an INDEX to improve student enrollment search performance.
12. Transaction Management – Demonstrates COMMIT and ROLLBACK operations.
13. Unpaid Enrollment Tracking – Identifies students who have enrolled but not completed payment.

## SQL Concepts Demonstrated

| Concept | Implementation |
|---|---|
| DDL | CREATE DATABASE, CREATE TABLE |
| DML | INSERT, UPDATE, DELETE |
| Constraints | PRIMARY KEY, FOREIGN KEY, UNIQUE, CHECK, NOT NULL |
| Filtering | WHERE, BETWEEN |
| Joins | INNER JOIN, LEFT JOIN |
| Subqueries | Nested SELECT queries |
| Aggregation | COUNT(), SUM() |
| Grouping | GROUP BY, HAVING |
| Views | CREATE VIEW |
| Indexing | CREATE INDEX |
| Transactions | BEGIN, COMMIT, ROLLBACK |

## Database Execution

### Prerequisites

- PostgreSQL
- pgAdmin 4
- Basic knowledge of SQL

## Expected Output

The database application produces the following results:

- Successfully created relational database tables.
- Student and course records.
- Student enrollment details.
- Department-wise student information.
- Course-wise enrollment statistics.
- Courses