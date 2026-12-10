# Student Performance Analytics and Management System

## Project Overview

The Student Performance Analytics and Management System is a Java-based application developed to manage student academic records and generate performance analytics.

The application uses modern Java programming features to process student information, calculate academic performance, identify top-performing students, and generate department-wise reports.

## Technologies Used

- Java 21
- Apache Maven
- Java Collections Framework
- Functional Interfaces
- Streams API
- Lambda Expressions
- Optional
- CompletableFuture


## Features Implemented

1. Student Record Management – Maintains student details, departments, semesters, and subject marks.
2. Student Data Display – Displays all available student records.
3. Performance Filtering – Filters students scoring above 75% using Predicate and Streams.
4. Average Calculation – Calculates average marks using `mapToDouble()` and `average()`.
5. Topper Identification – Identifies the student with the highest total marks.
6. Department-wise Grouping – Groups students based on their departments using `Collectors.groupingBy()`.
7. Student Ranking – Sorts students according to total marks using Comparator.
8. Optional Handling – Handles unavailable student records using Optional.
9. Performance Reporting – Generates department-wise student performance reports.
10. Asynchronous Processing – Uses CompletableFuture to generate performance reports asynchronously.

## Java Concepts Demonstrated

| Concept | Implementation |
|---|---|
| Object-Oriented Programming | Student class and encapsulation |
| Lambda Expressions | Functional operations |
| Predicate | Student performance filtering |
| Streams API | Filtering, mapping and processing records |
| Collectors | Department-wise grouping |
| Method References | Simplified functional operations |
| Comparator | Sorting student records |
| Optional | Handling missing student records |
| Immutable Collections | List.of() |
| CompletableFuture | Asynchronous report generation |

## Application Execution

### Prerequisites

- Java Development Kit (JDK) 21
- Apache Maven
- Java-supported IDE 


## Expected Output

The application displays the following sections:

1. All Student Records
2. Students Scoring Above 75%
3. Average Student Marks
4. Topper Details
5. Students Sorted by Total Marks
6. Department-wise Student Grouping
7. Optional Demonstration
8. Asynchronous Department-wise Performance Report

## Objective

To demonstrate practical knowledge of Java programming, functional programming, Streams API, modern Java features, collection processing, and asynchronous programming through a student performance management application.