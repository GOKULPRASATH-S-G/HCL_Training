package com.petportal.report;

import java.math.BigDecimal;
import java.util.Map;

public record AdoptionSummary(
        long totalApplications,
        Map<String, Long> applicationsByStatus,
        Map<String, Long> approvalsByShelter,
        BigDecimal feesCollected) {
}
