package com.hcl.assignment10.model;

/** Represents a student entity used in SRP and pattern demonstrations. */
public class Student {

  private final String id;
  private final String name;
  private final String email;

  public Student(String id, String name, String email) {
    this.id = id;
    this.name = name;
    this.email = email;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  @Override
  public String toString() {
    return "Student{id='" + id + "', name='" + name + "', email='" + email + "'}";
  }
}
