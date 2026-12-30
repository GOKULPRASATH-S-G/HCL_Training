package com.example.studentapp.student;

import com.example.studentapp.exception.StudentNotFoundException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final Map<Long, StudentResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public StudentController() {
        saveSeed("Asha Raman", "asha@example.com", "Computer Science");
        saveSeed("Vikram Shah", "vikram@example.com", "Data Engineering");
    }

    private void saveSeed(String name, String email, String department) {
        long id = idGenerator.incrementAndGet();
        store.put(id, new StudentResponse(id, name, email, department));
    }

    @GetMapping
    public List<StudentResponse> list() {
        return store.values().stream()
                .sorted(Comparator.comparing(StudentResponse::id))
                .toList();
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable("id") Long id) {
        StudentResponse student = store.get(id);
        if (student == null) {
            throw new StudentNotFoundException(id);
        }
        return student;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        long id = idGenerator.incrementAndGet();
        StudentResponse created = new StudentResponse(id, request.name().trim(),
                request.email().trim(), request.department().trim());
        store.put(id, created);
        return ResponseEntity.created(URI.create("/api/students/" + id)).body(created);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable("id") Long id, @Valid @RequestBody StudentRequest request) {
        if (!store.containsKey(id)) {
            throw new StudentNotFoundException(id);
        }
        StudentResponse updated = new StudentResponse(id, request.name().trim(),
                request.email().trim(), request.department().trim());
        store.put(id, updated);
        return updated;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        if (store.remove(id) == null) {
            throw new StudentNotFoundException(id);
        }
        return ResponseEntity.noContent().build();
    }

    public record StudentRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String department) {
    }

    public record StudentResponse(
            Long id,
            String name,
            String email,
            String department) {
    }
}
