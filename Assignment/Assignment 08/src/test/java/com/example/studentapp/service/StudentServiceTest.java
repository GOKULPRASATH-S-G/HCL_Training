package com.example.studentapp.service;

import com.example.studentapp.dto.StudentRequest;
import com.example.studentapp.dto.StudentResponse;
import com.example.studentapp.exception.StudentNotFoundException;
import com.example.studentapp.model.Student;
import com.example.studentapp.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Task 3: the repository is mocked, so no database is needed. */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @Captor
    private ArgumentCaptor<Student> studentCaptor;

    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService(repository, new GradeCalculator());
    }

    @Test
    @DisplayName("findById returns the student with grade and pass flag")
    void findById_existing_returnsResponse() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Student(1L, "Asha", 82)));

        StudentResponse result = service.findById(1L);

        assertEquals("Asha", result.name());
        assertEquals("A", result.grade());
        assertTrue(result.passed());
        verify(repository).findById(1L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    @DisplayName("findById throws when the student does not exist (failure case)")
    void findById_missing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        StudentNotFoundException ex =
                assertThrows(StudentNotFoundException.class, () -> service.findById(99L));

        assertEquals("Student not found: 99", ex.getMessage());
    }

    @Test
    @DisplayName("create trims the name, saves once, and returns the saved id")
    void create_savesTrimmedStudent() {
        when(repository.save(any(Student.class)))
                .thenAnswer(inv -> {
                    Student s = inv.getArgument(0);
                    return new Student(10L, s.getName(), s.getMarks());
                });

        StudentResponse result = service.create(new StudentRequest("  Ravi  ", 50));

        verify(repository).save(studentCaptor.capture());
        assertEquals("Ravi", studentCaptor.getValue().getName());
        assertEquals(50, studentCaptor.getValue().getMarks());
        assertEquals(10L, result.id());
        assertEquals("B", result.grade());
    }

    @Test
    @DisplayName("findPassed keeps only students with 50 or more marks")
    void findPassed_filtersOutFailingStudents() {
        when(repository.findAll()).thenReturn(List.of(
                new Student(1L, "Low", 49),
                new Student(2L, "Edge", 50),
                new Student(3L, "High", 90)));

        List<StudentResponse> passed = service.findPassed();

        assertEquals(List.of("Edge", "High"), passed.stream().map(StudentResponse::name).toList());
    }

    @Test
    @DisplayName("delete of a missing student throws and never touches deleteById")
    void delete_missing_throwsAndDoesNotDelete() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, () -> service.delete(5L));

        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete of an existing student calls the repository once")
    void delete_existing_deletes() {
        when(repository.existsById(5L)).thenReturn(true);

        service.delete(5L);

        verify(repository).deleteById(5L);
    }
}
