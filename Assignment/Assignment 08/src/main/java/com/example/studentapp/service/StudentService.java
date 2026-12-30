package com.example.studentapp.service;

import com.example.studentapp.dto.StudentRequest;
import com.example.studentapp.dto.StudentResponse;
import com.example.studentapp.exception.StudentNotFoundException;
import com.example.studentapp.model.Student;
import com.example.studentapp.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final GradeCalculator gradeCalculator;

    // Constructor injection: easy to test with a mock repository.
    public StudentService(StudentRepository repository, GradeCalculator gradeCalculator) {
        this.repository = repository;
        this.gradeCalculator = gradeCalculator;
    }

    public StudentResponse findById(Long id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    public List<StudentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<StudentResponse> findPassed() {
        return repository.findAll().stream()
                .filter(s -> gradeCalculator.isPass(s.getMarks()))
                .map(this::toResponse)
                .toList();
    }

    public StudentResponse create(StudentRequest request) {
        Student saved = repository.save(new Student(request.name().trim(), request.marks()));
        return toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getMarks(),
                gradeCalculator.grade(s.getMarks()), gradeCalculator.isPass(s.getMarks()));
    }
}
