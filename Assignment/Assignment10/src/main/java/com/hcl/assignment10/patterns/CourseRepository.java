package com.hcl.assignment10.patterns;

import com.hcl.assignment10.model.Course;
import java.util.List;
import java.util.Optional;

/**
 * Repository Pattern:
 *
 * <p>Defines a clean persistence abstraction for {@link Course} objects so business logic remains
 * decoupled from the underlying storage mechanism.
 */
public interface CourseRepository {

  void save(Course course);

  Optional<Course> findByCode(String code);

  List<Course> findAll();
}
