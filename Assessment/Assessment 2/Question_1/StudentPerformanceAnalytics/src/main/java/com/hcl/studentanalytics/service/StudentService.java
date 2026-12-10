package com.hcl.studentanalytics.service;

import com.hcl.studentanalytics.model.Student;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentService {

    private final List<Student> students;

    public StudentService(List<Student> students) {
        this.students = (students == null) ? List.of() : List.copyOf(students);
    }

    public List<Student> getAllStudents() {
        return students;
    }

    public List<Student> filterStudents(Predicate<Student> condition) {
        if (condition == null) {
            return List.of();
        }
        return students.stream()
                .filter(condition)
                .toList();
    }

    public List<Student> getStudentsAbovePercentage(double threshold) {
        Predicate<Student> aboveThreshold = student -> student.getPercentage() > threshold;
        return filterStudents(aboveThreshold);
    }

    public double calculateAverageTotalMarks() {
        return students.stream()
                .mapToDouble(Student::getTotalMarks)
                .average()
                .orElse(0.0);
    }

    public double calculateAveragePercentage() {
        return students.stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> findTopper() {
        return students.stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks)
                        .thenComparing(Comparator.comparingInt(Student::getStudentId).reversed()));
    }

    public List<Student> getStudentsSortedByTotalMarksDesc() {
        Comparator<Student> byTotalDesc = Comparator
                .comparingDouble(Student::getTotalMarks)
                .reversed()
                .thenComparingInt(Student::getStudentId);

        return students.stream()
                .sorted(byTotalDesc)
                .toList();
    }

    public Map<String, List<Student>> groupByDepartment() {
        return students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        LinkedHashMap::new,
                        Collectors.toUnmodifiableList()));
    }

    public Optional<Student> findStudentById(int studentId) {
        return students.stream()
                .filter(student -> student.getStudentId() == studentId)
                .findFirst();
    }
}
