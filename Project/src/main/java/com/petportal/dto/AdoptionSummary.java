package com.petportal.dto;

import java.util.Map;

public record AdoptionSummary(
        long totalApplications,
        Map<String, Long> applicationsByStatus,
        Map<String, Long> approvalsByShelter) {
}
