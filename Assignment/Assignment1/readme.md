# Assignment 1 – Modern Java (Java 8–21)

## Student Marks Analysis System

### 1. Introduction
The Student Marks Analysis System is a Java application developed using modern Java features. It stores student details, identifies passed students, calculates statistics, searches for students and generates reports with grades.

### 2. Functional Interfaces Used

**Predicate:**
Predicate is a functional interface used to check a condition and return a Boolean value. In this project, it is used to identify students who scored 50 or above.

**Function:**
Function is used to transform one value into another. Here, it converts student details into a formatted display string containing student ID, name and marks.

**Consumer:**
Consumer accepts a value and performs an operation without returning anything. It is used to print the formatted student details.

### 3. Stream API Operations

Stream API is used to process student records efficiently without writing lengthy loops.

The following operations are implemented:

- `filter()` – Filters students based on their marks.
- `map()` – Converts student objects into display strings.
- `forEach()` – Prints the student details.
- `count()` – Calculates the total number of passed students.
- `mapToDouble()` – Extracts marks for numerical calculations.
- `max()` – Finds the highest mark.
- `average()` – Calculates the average marks.

### 4. Optional

Optional is used to handle student searches safely. The application searches for a student using their ID and displays the student details if found. Otherwise, it displays a student-not-found message.

### 5. Text Blocks and Switch Expressions

Text Blocks are used to generate formatted multiline student reports. Switch Expressions are used to assign grades based on student marks.

### 6. Conclusion

This project helped me understand and implement modern Java features such as Records, Lambda Expressions, Functional Interfaces, Stream API, Optional, Text Blocks and Switch Expressions. It also improved my understanding of collection processing and functional programming in Java.