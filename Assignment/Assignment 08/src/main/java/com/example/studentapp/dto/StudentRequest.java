package com.example.studentapp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(
        @NotBlank(message = "name must not be blank") String name,
        @Min(value = 0, message = "marks must be at least 0")
        @Max(value = 100, message = "marks must be at most 100") int marks) {
}
