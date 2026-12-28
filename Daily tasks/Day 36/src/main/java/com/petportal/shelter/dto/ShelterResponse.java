package com.petportal.shelter.dto;

import java.time.LocalDateTime;

public record ShelterResponse(
        Long id,
        String name,
        String address,
        String city,
        String email,
        String phone,
        boolean active,
        LocalDateTime createdAt
) {}
