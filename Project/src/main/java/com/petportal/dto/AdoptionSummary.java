package com.petportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Adoption statistics breakdown by status and shelter")
public record AdoptionSummary(
        @Schema(description = "Total adoption applications submitted", example = "12") long totalApplications,
        @Schema(description = "Application counts keyed by ApplicationStatus",
                example = "{\"SUBMITTED\": 4, \"APPROVED\": 6, \"REJECTED\": 2}")
        Map<String, Long> applicationsByStatus,
        @Schema(description = "Approved adoption counts keyed by shelter name",
                example = "{\"Hope Paws Shelter\": 6}")
        Map<String, Long> approvalsByShelter) {
}
