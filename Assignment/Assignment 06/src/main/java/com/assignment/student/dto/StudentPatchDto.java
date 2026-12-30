package com.assignment.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Request payload for partial student updates (PATCH). Null fields are left unchanged.
 */
public record StudentPatchDto(
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        String fullName,

        @Email(message = "Please provide a valid email address")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @Min(value = 16, message = "Age must be at least 16")
        @Max(value = 100, message = "Age must not exceed 100")
        Integer age,

        @Size(min = 2, max = 100, message = "Course must be between 2 and 100 characters")
        String course
) {
}
