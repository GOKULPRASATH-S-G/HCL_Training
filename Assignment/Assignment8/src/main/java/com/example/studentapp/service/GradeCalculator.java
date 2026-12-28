package com.example.studentapp.service;

import org.springframework.stereotype.Component;

/**
 * Grade scheme used by the tests (change it to match your Assignment 2 scheme):
 *   75-100 -> A,  50-74 -> B,  0-49 -> F.   Pass mark = 50.
 */
@Component
public class GradeCalculator {

    public static final int PASS_MARK = 50;
    public static final int DISTINCTION_MARK = 75;

    public String grade(int marks) {
        validate(marks);
        if (marks >= DISTINCTION_MARK) {
            return "A";
        }
        if (marks >= PASS_MARK) {
            return "B";
        }
        return "F";
    }

    public boolean isPass(int marks) {
        validate(marks);
        return marks >= PASS_MARK;
    }

    private void validate(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("marks must be between 0 and 100 but was " + marks);
        }
    }
}
