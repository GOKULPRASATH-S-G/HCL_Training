package com.hcl.assignment10.patterns;

/**
 * Builder Pattern:
 *
 * <p>Constructs an immutable {@link StudentProfile} step by step with required fields ({@code id},
 * {@code name}) and optional fields ({@code email}, {@code department}, {@code gpa}, {@code
 * scholarshipEligible}) without telescoping constructors.
 */
public class StudentProfile {

  private final String id;
  private final String name;
  private final String email;
  private final String department;
  private final double gpa;
  private final boolean scholarshipEligible;

  private StudentProfile(Builder builder) {
    this.id = builder.id;
    this.name = builder.name;
    this.email = builder.email;
    this.department = builder.department;
    this.gpa = builder.gpa;
    this.scholarshipEligible = builder.scholarshipEligible;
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

  public String getDepartment() {
    return department;
  }

  public double getGpa() {
    return gpa;
  }

  public boolean isScholarshipEligible() {
    return scholarshipEligible;
  }

  @Override
  public String toString() {
    return "StudentProfile{id='"
        + id
        + "', name='"
        + name
        + "', email='"
        + email
        + "', department='"
        + department
        + "', gpa="
        + gpa
        + ", scholarshipEligible="
        + scholarshipEligible
        + "}";
  }

  public static class Builder {

    private final String id;
    private final String name;
    private String email = "";
    private String department = "General";
    private double gpa = 0.0;
    private boolean scholarshipEligible = false;

    public Builder(String id, String name) {
      if (id == null || id.isBlank() || name == null || name.isBlank()) {
        throw new IllegalArgumentException("ID and name are required to build a StudentProfile.");
      }
      this.id = id;
      this.name = name;
    }

    public Builder email(String email) {
      this.email = email;
      return this;
    }

    public Builder department(String department) {
      this.department = department;
      return this;
    }

    public Builder gpa(double gpa) {
      this.gpa = gpa;
      return this;
    }

    public Builder scholarshipEligible(boolean scholarshipEligible) {
      this.scholarshipEligible = scholarshipEligible;
      return this;
    }

    public StudentProfile build() {
      return new StudentProfile(this);
    }
  }
}
