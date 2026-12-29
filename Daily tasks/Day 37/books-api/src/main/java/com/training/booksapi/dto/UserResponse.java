package com.training.booksapi.dto;

import com.training.booksapi.entity.Role;

public record UserResponse(
        Long id,
        String username,
        Role role) {
}
