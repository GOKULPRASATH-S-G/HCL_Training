package com.petportal.controller;

import com.petportal.dto.AdoptionDtos.ApplicationResponse;
import com.petportal.dto.AdoptionDtos.CertificateResponse;
import com.petportal.dto.AdoptionDtos.ScheduleHomeVisitRequest;
import com.petportal.dto.AdoptionDtos.SubmitApplicationRequest;
import com.petportal.dto.PageResponse;
import com.petportal.model.ApplicationStatus;
import com.petportal.security.AuthenticatedUser;
import com.petportal.service.AdoptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adoptions", description = "Adoption application submission, staff review workflow, home visits, and certificates")
@RestController
@RequestMapping("/api/v1/adoptions")
@Validated
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    /** FR2: an adopter applies for a pet. */
    @Operation(
            summary = "Submit an adoption application",
            description = "Allowed roles: ADOPTER. Submits an application for an open pet linked to the caller's "
                    + "owner profile and returns the created ApplicationResponse with a Location header.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Submit application",
                                    value = """
                                            {
                                              "petId": 1,
                                              "homeDescription": "Fenced ground-floor yard and daily morning walks"
                                            }
                                            """))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Application submitted"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not ADOPTER",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet or user not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Pet is not open for adoption",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @PreAuthorize("hasRole('ADOPTER')")
    public ResponseEntity<ApplicationResponse> submit(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Valid @RequestBody SubmitApplicationRequest request) {
        ApplicationResponse created = adoptionService.submit(caller.id(), request);
        return ResponseEntity.created(URI.create("/api/v1/adoptions/" + created.id())).body(created);
    }

    /** Staff work queue, filterable by status. */
    @Operation(
            summary = "List adoption applications with optional status filter",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Returns a 0-based PageResponse of ApplicationResponse "
                    + "records, optionally filtered by status and sorted by createdAt or status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of adoption applications returned"),
            @ApiResponse(responseCode = "400", description = "Invalid status, pagination, or sort parameter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public PageResponse<ApplicationResponse> list(
            @RequestParam(name = "status", required = false) ApplicationStatus status,
            @ParameterObject @PageableDefault(
                    size = PageResponse.DEFAULT_PAGE_SIZE,
                    sort = AdoptionService.DEFAULT_SORT_PROPERTY,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return adoptionService.list(status, pageable);
    }

    @Operation(
            summary = "Get an adoption application by ID",
            description = "Allowed roles: ADMIN, SHELTER_STAFF, or the owning ADOPTER. Returns the ApplicationResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application returned"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive application ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller cannot access this application",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Application not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApplicationResponse get(
            @PathVariable("id") @Positive Long id,
            @AuthenticationPrincipal AuthenticatedUser caller) {
        return adoptionService.get(id, caller);
    }

    /** FR3: staff starts reviewing an application. */
    @Operation(
            summary = "Start review of an adoption application",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Transitions a SUBMITTED application to UNDER_REVIEW "
                    + "and returns the updated ApplicationResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application moved to UNDER_REVIEW"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive application ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Application not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Invalid application state transition",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public ApplicationResponse startReview(@PathVariable("id") @Positive Long id) {
        return adoptionService.startReview(id);
    }

    /** FR3: staff schedules a home visit. */
    @Operation(
            summary = "Schedule a home visit for an application",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Schedules a home visit, moves the application to "
                    + "HOME_VISIT_SCHEDULED, reserves the pet, and returns the updated ApplicationResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Home visit scheduled"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or application ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Application not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Invalid application state or pet already adopted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/home-visits")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public ApplicationResponse scheduleHomeVisit(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody ScheduleHomeVisitRequest request) {
        return adoptionService.scheduleHomeVisit(id, request.scheduledAt());
    }

    /** FR4: staff approves the adoption. */
    @Operation(
            summary = "Approve an adoption application",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Approves the application, marks the pet ADOPTED, "
                    + "rejects competing open applications, and returns the updated ApplicationResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Adoption approved"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive application ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Application not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Invalid state, pet already adopted, or optimistic lock conflict",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public ApplicationResponse approve(@PathVariable("id") @Positive Long id) {
        return adoptionService.approve(id);
    }

    @Operation(
            summary = "Reject an adoption application",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Rejects an open application and returns the updated "
                    + "ApplicationResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application rejected"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive application ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Application not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Application already decided",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public ApplicationResponse reject(@PathVariable("id") @Positive Long id) {
        return adoptionService.reject(id);
    }

    @Operation(
            summary = "Get adoption certificate for an approved application",
            description = "Allowed roles: ADMIN, SHELTER_STAFF, or the owning ADOPTER. Returns a CertificateResponse "
                    + "for an approved adoption application.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Adoption certificate returned"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive application ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller cannot access this certificate",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Application not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Application is not approved",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}/certificate")
    @PreAuthorize("isAuthenticated()")
    public CertificateResponse certificate(
            @PathVariable("id") @Positive Long id,
            @AuthenticationPrincipal AuthenticatedUser caller) {
        return CertificateResponse.from(adoptionService.certificate(id, caller));
    }
}
