# Assignment 1 — Functional Interfaces

## Problem statement

1. Create a Student class or record with student ID, name, and marks. Store at least ten students in a collection.
2. Use Predicate to filter students who scored 50 or above.
3. Use Function to convert each student into a display string.
4. Use Consumer to print the result.

## Implementation

- `Student.java` defines a Java record containing the student ID, name, and marks.
- `Main.java` stores ten student records in a `List`.
- `Predicate<Student>` checks whether marks are at least 50.
- `Function<Student, String>` converts each student into a display string.
- `Consumer<Student>` prints the formatted details.
- A stream filters the students and sends each passed student to the Consumer.

## Sample output

```text
Students who scored 50 or above:
101 | Arun | Marks: 85.0
103 | Karthik | Marks: 92.0
104 | David | Marks: 65.0
106 | Raj | Marks: 78.0
107 | Vijay | Marks: 55.0
108 | Ajay | Marks: 95.0
110 | Hari | Marks: 70.0
```

## Learning reflection

This assignment demonstrates how Java functional interfaces can represent small operations. Predicate is used for a condition, Function transforms a value, and Consumer performs an action without returning a value.
