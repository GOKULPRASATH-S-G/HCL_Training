# Assignment 4 – Maven, IDE, and Debugging

## Objective
To understand Maven project structure, external dependencies, Maven build phases, IDE debugging, and Java stack trace analysis.

## Technologies Used
- Java 21
- Apache Maven 3.9.9
- JUnit 5
- Antigravity IDE


## Tasks Completed

### 1. Maven Project Creation
Created a Java Maven project using the standard Maven directory structure.

### 2. External Dependency
Added JUnit 5 as an external dependency.

**Purpose:** JUnit 5 is used to write and execute automated unit tests for Java methods.

### 3. Maven Build Phases
Successfully executed the following Maven phases:

- `mvn clean compile` – Compiled the project source code.
- `mvn test` – Executed unit tests.
- `mvn package` – Packaged the application into a JAR file.

### 4. IDE Debugging
Created a logical defect in the `calculateTotal()` method by using addition instead of multiplication.

Used breakpoints, Step Into, Step Over, and variable inspection to identify the issue.

**Incorrect result:** 1005

**Expected result:** 5000

**Correction:** Replaced the addition operator (`+`) with the multiplication operator (`*`).

### 5. Stack Trace Analysis
Generated and inspected a Java `ArithmeticException` caused by division by zero.

Identified:
- Exception type: `ArithmeticException`
- Error message: `/ by zero`
- Source: Division by a variable with value zero.
- Next debugging step: Inspect the variable and correct the division logic.

## Test Results

- Maven compile: BUILD SUCCESS
- Maven test: BUILD SUCCESS
- Maven package: BUILD SUCCESS
- Unit tests: 1 passed, 0 failures

## Conclusion

Successfully completed the assignment by creating a Maven project, adding an external dependency, executing Maven build phases, debugging a logical defect, and analysing a Java stack trace.