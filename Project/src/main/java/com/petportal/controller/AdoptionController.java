package com.petportal.controller;

import com.petportal.dto.AdoptionDtos.ApplicationResponse;
import com.petportal.dto.AdoptionDtos.CertificateResponse;
import com.petportal.dto.AdoptionDtos.ScheduleHomeVisitRequest;
import com.petportal.dto.AdoptionDtos.SubmitApplicationRequest;
import com.petportal.common.web.AllowedRoles;
import com.petportal.model.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.petportal.model.ApplicationStatus;
import com.petportal.service.AdoptionService;

@RestController
@RequestMapping("/api/v1/adoptions")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    /** FR2: an adopter applies for a pet. */
    @Operation(summary = "Submit an adoption application")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Application submitted"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error"),
            @ApiResponse(responseCode = "404", description = "Pet not found"),
            @ApiResponse(responseCode = "409", description = "Pet is not open for adoption")
    })
    @PostMapping
    @AllowedRoles(Role.ADOPTER)
    public ResponseEntity<ApplicationResponse> submit(@Valid @RequestBody SubmitApplicationRequest request) {
        ApplicationResponse created = adoptionService.submit(request);
        return ResponseEntity.created(URI.create("/api/v1/adoptions/" + created.id())).body(created);
    }

    /** Staff work queue, filterable by status. */
    @Operation(summary = "List adoption applications with optional status filter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of adoption applications"),
            @ApiResponse(responseCode = "400", description = "Invalid status or pagination parameter")
    })
    @GetMapping
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public Page<ApplicationResponse> list(
            @RequestParam(name = "status", required = false) ApplicationStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return adoptionService.list(status, pageable);
    }

    /** FR3: staff starts reviewing an application. */
    @Operation(summary = "Start review of an adoption application")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application moved to review"),
            @ApiResponse(responseCode = "400", description = "Invalid application ID"),
            @ApiResponse(responseCode = "404", description = "Application not found"),
            @ApiResponse(responseCode = "409", description = "Invalid application state transition")
    })
    @PostMapping("/{id}/review")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public ApplicationResponse startReview(@PathVariable("id") Long id) {
        return adoptionService.startReview(id);
    }

    /** FR3: staff schedules a home visit. */
    @Operation(summary = "Schedule a home visit for an application")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Home visit scheduled"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or application ID"),
            @ApiResponse(responseCode = "404", description = "Application not found"),
            @ApiResponse(responseCode = "409", description = "Invalid application state or pet already adopted")
    })
    @PostMapping("/{id}/home-visits")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public ApplicationResponse scheduleHomeVisit(@PathVariable("id") Long id,
            @Valid @RequestBody ScheduleHomeVisitRequest request) {
        return adoptionService.scheduleHomeVisit(id, request.scheduledAt());
    }

    /** FR4: staff approves the adoption. */
    @Operation(summary = "Approve an adoption application")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Adoption approved"),
            @ApiResponse(responseCode = "400", description = "Invalid application ID"),
            @ApiResponse(responseCode = "404", description = "Application not found"),
            @ApiResponse(responseCode = "409", description = "Invalid state or concurrent adoption conflict")
    })
    @PostMapping("/{id}/approve")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public ApplicationResponse approve(@PathVariable("id") Long id) {
        return adoptionService.approve(id);
    }

    @Operation(summary = "Reject an adoption application")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application rejected"),
            @ApiResponse(responseCode = "400", description = "Invalid application ID"),
            @ApiResponse(responseCode = "404", description = "Application not found"),
            @ApiResponse(responseCode = "409", description = "Application already decided")
    })
    @PostMapping("/{id}/reject")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public ApplicationResponse reject(@PathVariable("id") Long id) {
        return adoptionService.reject(id);
    }

    @Operation(summary = "Get adoption certificate for an approved application")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Adoption certificate issued"),
            @ApiResponse(responseCode = "400", description = "Invalid application ID"),
            @ApiResponse(responseCode = "404", description = "Application not found"),
            @ApiResponse(responseCode = "409", description = "Application is not approved")
    })
    @GetMapping("/{id}/certificate")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public CertificateResponse certificate(@PathVariable("id") Long id) {
        return CertificateResponse.from(adoptionService.certificate(id));
    }
}
