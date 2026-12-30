package com.example.studentapp.dto;

public record StudentResponse(Long id, String name, int marks, String grade, boolean passed) {
}
