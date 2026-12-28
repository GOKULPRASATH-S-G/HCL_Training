package com.example.studentapp.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tasks 1 and 2: plain JUnit 5 unit tests plus parameterized boundary tests. */
class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @Test
    @DisplayName("a typical distinction mark gives grade A")
    void typicalMark_givesA() {
        assertEquals("A", calculator.grade(90));
    }

    @ParameterizedTest(name = "{0} marks -> grade {1}")
    @CsvSource({
            "0,   F",    // lowest valid
            "49,  F",    // just below pass
            "50,  B",    // exactly pass
            "74,  B",    // just below distinction
            "75,  A",    // exactly distinction
            "100, A"     // highest valid
    })
    void grade_atBoundaries(int marks, String expectedGrade) {
        assertEquals(expectedGrade, calculator.grade(marks));
    }

    @ParameterizedTest(name = "{0} marks -> pass={1}")
    @CsvSource({
            "0,   false",
            "49,  false",
            "50,  true",
            "74,  true",
            "75,  true",
            "100, true"
    })
    void isPass_atBoundaries(int marks, boolean expectedPass) {
        assertEquals(expectedPass, calculator.isPass(marks));
    }

    @ParameterizedTest(name = "invalid marks {0} is rejected")
    @ValueSource(ints = {-1, 101, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void invalidMarks_throwException(int marks) {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> calculator.grade(marks));
        assertTrue(ex.getMessage().contains(String.valueOf(marks)));
        assertThrows(IllegalArgumentException.class, () -> calculator.isPass(marks));
    }
}
