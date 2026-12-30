package com.hcl.assignment10.patterns;

import com.hcl.assignment10.model.Course;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Simulated in-memory implementation of {@link CourseRepository}. */
public class InMemoryCourseRepository implements CourseRepository {

  private final Map<String, Course> courseStore = new LinkedHashMap<>();

  @Override
  public void save(Course course) {
    courseStore.put(course.getCode(), course);
  }

  @Override
  public Optional<Course> findByCode(String code) {
    return Optional.ofNullable(courseStore.get(code));
  }

  @Override
  public List<Course> findAll() {
    return new ArrayList<>(courseStore.values());
  }
}
