package com.petportal.controller;

import com.petportal.common.web.AllowedRoles;
import com.petportal.model.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.petportal.dto.AdoptionSummary;
import com.petportal.service.ReportService;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** FR8: admin view of adoption statistics. (Role check arrives with Spring Security.) */
    @Operation(summary = "Get adoption summary statistics")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Adoption summary returned")
    })
    @GetMapping("/adoptions/summary")
    @AllowedRoles(Role.ADMIN)
    public AdoptionSummary adoptionSummary() {
        return reportService.summary();
    }
}
