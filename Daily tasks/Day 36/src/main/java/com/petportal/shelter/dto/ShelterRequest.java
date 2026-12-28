package com.petportal.shelter.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShelterRequest(
        @NotBlank(message = "Shelter name is required")
        @Size(max = 100, message = "Shelter name cannot exceed 100 characters")
        String name,

        @NotBlank(message = "Address is required")
        @Size(max = 150, message = "Address cannot exceed 150 characters")
        String address,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        String email,

        @Size(max = 20, message = "Phone cannot exceed 20 characters")
        String phone
) {}
