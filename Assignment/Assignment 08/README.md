# Assignment 8 – Backend Testing and Code Quality

## Overview

This assignment focuses on testing Spring Boot applications and improving code quality using JUnit 5, Mockito, and code coverage tools.

The objective is to write unit tests, test boundary conditions, mock repository dependencies, perform REST endpoint testing, and analyse code quality.

## Technologies Used

- Java 21
- Spring Boot
- Maven
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- JaCoCo (Code Coverage)
- Code Quality Analysis Tools

## Implementation

### 1. JUnit 5 Unit Testing

- Created unit tests for a grade calculator or student service.
- Used JUnit 5 annotations to organize and execute test cases.
- Verified application logic using assertions.
- Tested normal and invalid input scenarios.

### 2. Parameterized Testing

- Implemented parameterized tests using JUnit 5.
- Tested boundary marks:
  - 0
  - 49
  - 50
  - 74
  - 75
  - 100
- Verified the expected results for each input value.

### 3. Mockito Testing

- Used Mockito to mock repository dependencies.
- Tested service-layer behaviour without requiring actual database interactions.
- Verified repository method calls and service responses.
- Used mock objects to isolate the unit under testing.

### 4. Integration and MockMvc Testing

- Implemented at least one integration or MockMvc test for a REST endpoint.
- Verified HTTP response status codes.
- Tested endpoint behaviour and response handling.
- Checked whether the API returned the expected results.

### 5. Code Coverage Analysis

- Generated a code coverage report using JaCoCo.
- Analysed how much of the application code was executed during testing.
- Reviewed covered and uncovered sections.
- Understood that high code coverage does not guarantee that the application is free from defects.

### 6. Code Quality Analysis

- Performed a code-quality scan using an available tool.
- Reviewed the reported findings.
- Classified issues based on severity:
  - Critical
  - Major
  - Minor
- Identified possible improvements to code readability, maintainability, and reliability.

## Testing and Verification

- Executed JUnit 5 unit tests.
- Verified parameterized test results for boundary marks.
- Tested service behaviour using Mockito.
- Executed REST endpoint tests using MockMvc or integration testing.
- Generated and reviewed the code coverage report.
- Reviewed code-quality findings and classified them by severity.

## Conclusion

This assignment demonstrates backend testing and code quality practices using JUnit 5, Mockito, and code coverage tools. It helps improve application reliability by testing business logic, boundary conditions, repository interactions, and REST API behaviour.