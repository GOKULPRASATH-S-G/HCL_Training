package com.hcl.assignment10.srp;

import com.hcl.assignment10.model.Student;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Responsibility 2 (SRP): Handles simulated student database persistence only. */
public class StudentRepository {

  private final Map<String, Student> studentStore = new HashMap<>();

  public void save(Student student) {
    studentStore.put(student.getId(), student);
    System.out.println("[StudentRepository] Saved student in memory: " + student.getId());
  }

  public Optional<Student> findById(String id) {
    return Optional.ofNullable(studentStore.get(id));
  }

  public int count() {
    return studentStore.size();
  }
}
