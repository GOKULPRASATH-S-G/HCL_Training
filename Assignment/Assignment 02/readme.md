# Assignment 2 — Modern Java (8–21)

## Student Marks Analysis

### Objective
The objective of this program is to analyze student marks using modern Java features. It stores student details, calculates academic statistics, searches for a student, and generates grade reports.

### Implementation and Concepts Used

**1. Student Record**

A Java record named `Student` stores the student ID, name, and marks. Records provide a simple way to represent data.

**2. Stream API**

The Stream API is used to process the student collection without writing repetitive loops.

- `filter()` selects students whose marks are 50 or above.
- `count()` calculates the number of passed students.
- `mapToDouble()` converts student marks into a stream of numeric values.
- `max()` finds the highest mark.
- `average()` calculates the average marks.

These operations help process the collection in a readable and efficient way.

**3. Optional**

`Optional<Student>` is used when searching for a student by ID. Since the student may not exist, Optional helps handle the missing result safely. The program displays a message when the student is not found.

**4. Text Blocks**

A Java text block is used to format the student grade report across multiple lines. The `formatted()` method inserts the student's details into the report.

**5. Switch Expression**

A switch expression maps student marks to grades. It makes the grade calculation easier to read and returns a grade value based on the marks.

### Sample Results

- Total students: 10
- Passed students: 7
- Highest mark: 95.0
- Average mark: 66.50
- Search for student ID 115: Student not found

### Conclusion

This assignment demonstrates the use of Java records, Stream API, Optional, text blocks, and switch expressions. These features make the program more readable and help handle collection processing and missing search results effectively.