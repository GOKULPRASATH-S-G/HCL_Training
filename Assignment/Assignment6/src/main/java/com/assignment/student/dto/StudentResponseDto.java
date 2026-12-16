package com.assignment.student.dto;

/**
 * Response payload returned to API callers.
 */
public record StudentResponseDto(
        Long id,
        String fullName,
        String email,
        Integer age,
        String course
) {
}
