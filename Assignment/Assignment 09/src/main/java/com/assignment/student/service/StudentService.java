package com.assignment.student.service;

import com.assignment.student.dto.StudentPatchDto;
import com.assignment.student.dto.StudentRequestDto;
import com.assignment.student.dto.StudentResponseDto;
import com.assignment.student.entity.Student;
import com.assignment.student.exception.DuplicateEmailException;
import com.assignment.student.exception.StudentNotFoundException;
import com.assignment.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Contains business rules and coordinates persistence for student records.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    @Transactional(readOnly = true)
    public List<StudentResponseDto> getAllStudents() {
        logger.info("Fetching all student records");
        return studentRepository.findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(Long id) {
        logger.info("Fetching student with ID: {}", id);
        Student student = findStudentOrThrow(id);
        return toResponseDto(student);
    }

    @Transactional
    public StudentResponseDto createStudent(StudentRequestDto request) {
        logger.info("Creating a new student record");
        String normalizedEmail = request.email().trim();
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        Student student = new Student(
                request.fullName().trim(),
                normalizedEmail,
                request.age(),
                request.course().trim());

        Student savedStudent = studentRepository.save(student);
        return toResponseDto(savedStudent);
    }

    @Transactional
    public StudentResponseDto updateStudent(Long id, StudentRequestDto request) {
        logger.info("Updating student with ID: {}", id);
        Student existing = findStudentOrThrow(id);
        String normalizedEmail = request.email().trim();

        ensureEmailAvailableForUpdate(existing, normalizedEmail);

        existing.setFullName(request.fullName().trim());
        existing.setEmail(normalizedEmail);
        existing.setAge(request.age());
        existing.setCourse(request.course().trim());

        Student updatedStudent = studentRepository.save(existing);
        return toResponseDto(updatedStudent);
    }

    @Transactional
    public StudentResponseDto patchStudent(Long id, StudentPatchDto request) {
        Student existing = findStudentOrThrow(id);

        if (request.fullName() != null) {
            existing.setFullName(requireNonBlankText(request.fullName(), "fullName"));
        }
        if (request.email() != null) {
            String normalizedEmail = requireNonBlankText(request.email(), "email");
            ensureEmailAvailableForUpdate(existing, normalizedEmail);
            existing.setEmail(normalizedEmail);
        }
        if (request.age() != null) {
            existing.setAge(request.age());
        }
        if (request.course() != null) {
            existing.setCourse(requireNonBlankText(request.course(), "course"));
        }

        Student patchedStudent = studentRepository.save(existing);
        return toResponseDto(patchedStudent);
    }

    @Transactional
    public void deleteStudent(Long id) {
        logger.info("Deleting student with ID: {}", id);
        Student existing = findStudentOrThrow(id);
        studentRepository.delete(existing);
    }

    private Student findStudentOrThrow(Long id) {
        logger.warn("Student not found with ID: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));

    }

    private void ensureEmailAvailableForUpdate(Student existing, String newEmail) {
        if (!existing.getEmail().equalsIgnoreCase(newEmail)
                && studentRepository.existsByEmailIgnoreCase(newEmail)) {
            logger.warn("Student creation failed due to duplicate email");
            throw new DuplicateEmailException(newEmail);
        }
    }

    private String requireNonBlankText(String value, String fieldName) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank when provided");
        }
        return trimmed;
    }

    private StudentResponseDto toResponseDto(Student student) {
        return new StudentResponseDto(
                student.getId(),
                student.getFullName(),
                student.getEmail(),
                student.getAge(),
                student.getCourse());
    }
}
