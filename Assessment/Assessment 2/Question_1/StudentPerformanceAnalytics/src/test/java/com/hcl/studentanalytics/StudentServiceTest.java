package com.hcl.studentanalytics;

import com.hcl.studentanalytics.data.StudentData;
import com.hcl.studentanalytics.model.Student;
import com.hcl.studentanalytics.report.PerformanceReport;
import com.hcl.studentanalytics.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentServiceTest {

    @Test
    void studentMarksValidationRejectsOutOfRangeValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student(201, "Invalid Low", "Computer Science", 3, -1.0, 80.0, 90.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Student(202, "Invalid High", "Computer Science", 3, 80.0, 101.0, 90.0));
    }

    @Test
    void calculatesTotalMarksAndPercentageCorrectly() {
        Student student = new Student(203, "Test Student", "Electronics", 4, 80.0, 90.0, 100.0);
        assertEquals(270.0, student.getTotalMarks(), 0.001);
        assertEquals(90.0, student.getPercentage(), 0.001);
    }

    @Test
    void filtersStudentsAbove75PercentAndFindsTopper() {
        StudentService service = new StudentService(StudentData.getStudents());

        List<Student> highScorers = service.getStudentsAbovePercentage(75.0);
        assertEquals(8, highScorers.size());
        assertTrue(highScorers.stream().allMatch(s -> s.getPercentage() > 75.0));

        Optional<Student> topper = service.findTopper();
        assertTrue(topper.isPresent());
        assertEquals(107, topper.get().getStudentId());
        assertEquals("Vikram Patel", topper.get().getStudentName());
    }

    @Test
    void groupsByDepartmentSortsAndHandlesMissingRecordsSafely() {
        StudentService service = new StudentService(StudentData.getStudents());

        Map<String, List<Student>> grouped = service.groupByDepartment();
        assertEquals(4, grouped.size());
        assertEquals(3, grouped.get("Computer Science").size());

        List<Student> sorted = service.getStudentsSortedByTotalMarksDesc();
        assertEquals(107, sorted.get(0).getStudentId());
        assertTrue(sorted.get(0).getTotalMarks() >= sorted.get(sorted.size() - 1).getTotalMarks());

        assertTrue(service.findStudentById(104).isPresent());
        assertFalse(service.findStudentById(999).isPresent());
    }

    @Test
    void handlesEmptyListAndGeneratesAsyncDepartmentReport() {
        StudentService emptyService = new StudentService(List.of());
        assertEquals(0.0, emptyService.calculateAverageTotalMarks(), 0.001);
        assertTrue(emptyService.findTopper().isEmpty());

        PerformanceReport emptyReport = new PerformanceReport(emptyService);
        assertTrue(emptyReport.buildDepartmentSummaries().isEmpty());

        PerformanceReport report = new PerformanceReport(new StudentService(StudentData.getStudents()));
        String asyncText = report.generateDepartmentReportAsync().join();
        assertTrue(asyncText.contains("Computer Science"));
        assertTrue(asyncText.contains("Artificial Intelligence"));
        assertTrue(asyncText.contains("Vikram Patel"));
    }
}
