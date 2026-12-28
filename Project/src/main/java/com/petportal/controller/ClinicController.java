package com.petportal.controller;

import com.petportal.dto.ClinicDtos.AppointmentResponse;
import com.petportal.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.dto.ClinicDtos.RecordVisitRequest;
import com.petportal.dto.ClinicDtos.UpdateAppointmentRequest;
import com.petportal.dto.ClinicDtos.VisitResponse;
import com.petportal.dto.PageResponse;
import com.petportal.security.AuthenticatedUser;
import com.petportal.service.ClinicService;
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
import java.util.List;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Clinic", description = "Veterinary appointment scheduling and clinical visit records")
@RestController
@Validated
public class ClinicController {

    private final ClinicService clinicService;

    public ClinicController(ClinicService clinicService) {
        this.clinicService = clinicService;
    }

    /** FR5: owner books a vet appointment. */
    @Operation(
            summary = "Book a vet appointment for an owned pet",
            description = "Allowed roles: ADOPTER (must own the pet). Schedules an appointment with a veterinarian "
                    + "and returns the created AppointmentResponse with a Location header.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Book wellness appointment",
                                    value = """
                                            {
                                              "petId": 1,
                                              "vetId": 1,
                                              "scheduledAt": "2027-01-10T09:30:00Z",
                                              "reason": "Annual wellness exam and dental check"
                                            }
                                            """))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Appointment booked"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not ADOPTER or caller does not own the pet",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "User, pet, or vet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Vet already booked for that slot",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/api/v1/appointments")
    @PreAuthorize("hasRole('ADOPTER')")
    public ResponseEntity<AppointmentResponse> book(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Valid @RequestBody BookAppointmentRequest request) {
        AppointmentResponse created = clinicService.book(caller.id(), request);
        return ResponseEntity.created(URI.create("/api/v1/appointments/" + created.id())).body(created);
    }

    @Operation(
            summary = "Reschedule an existing vet appointment",
            description = "Allowed roles: ADMIN, or ADOPTER (must own the pet). Updates scheduledAt and reason and "
                    + "returns the updated AppointmentResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Appointment rescheduled"),
            @ApiResponse(responseCode = "400", description = "Invalid appointment ID or request body",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted or caller does not own the pet",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Appointment not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Vet already booked for that slot",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/api/v1/appointments/{id}")
    @PreAuthorize("hasAnyRole('ADOPTER', 'ADMIN')")
    public AppointmentResponse reschedule(
            @PathVariable("id") @Positive Long id,
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Valid @RequestBody UpdateAppointmentRequest request) {
        return clinicService.reschedule(id, caller, request);
    }

    @Operation(
            summary = "Cancel and delete a vet appointment",
            description = "Allowed roles: ADMIN, or ADOPTER (must own the pet). Deletes the appointment and returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Appointment cancelled", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive appointment ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted or caller does not own the pet",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Appointment not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/api/v1/appointments/{id}")
    @PreAuthorize("hasAnyRole('ADOPTER', 'ADMIN')")
    public ResponseEntity<Void> cancel(
            @PathVariable("id") @Positive Long id,
            @AuthenticationPrincipal AuthenticatedUser caller) {
        clinicService.cancelAppointment(id, caller);
        return ResponseEntity.noContent().build();
    }

    /** FR6: vet records a medical visit. */
    @Operation(
            summary = "Record medical visit notes for a pet",
            description = "Allowed roles: VETERINARIAN, ADMIN. Appends a clinical visit record to the pet's history "
                    + "and returns the created VisitResponse with a Location header.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Clinical visit notes",
                                    value = """
                                            {
                                              "vetId": 1,
                                              "notes": "Weight 18.4 kg, heart and lungs clear, booster due in 6 months."
                                            }
                                            """))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Visit recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet or vet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/api/v1/pets/{petId}/visits")
    @PreAuthorize("hasAnyRole('VETERINARIAN', 'ADMIN')")
    public ResponseEntity<VisitResponse> recordVisit(@PathVariable("petId") @Positive Long petId,
            @Valid @RequestBody RecordVisitRequest request) {
        VisitResponse created = clinicService.recordVisit(petId, request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + petId + "/visits/" + created.id())).body(created);
    }

    @Operation(
            summary = "List visit history for a pet",
            description = "Allowed roles: ADMIN, SHELTER_STAFF, VETERINARIAN, or owning ADOPTER. Returns VisitResponse "
                    + "records ordered newest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Visit history returned"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive pet ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Adopter caller does not own the pet",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/api/v1/pets/{petId}/visits")
    @PreAuthorize("isAuthenticated()")
    public List<VisitResponse> visits(
            @PathVariable("petId") @Positive Long petId,
            @AuthenticationPrincipal AuthenticatedUser caller) {
        return clinicService.visits(petId, caller);
    }

    @Operation(
            summary = "List paginated visit history for a pet",
            description = "Allowed roles: ADMIN, SHELTER_STAFF, VETERINARIAN, or owning ADOPTER. Returns a 0-based "
                    + "PageResponse of VisitResponse records sorted by visitedAt.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of visit records returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID, pagination, or sort parameter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Adopter caller does not own the pet",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/api/v1/pets/{petId}/visits/page")
    @PreAuthorize("isAuthenticated()")
    public PageResponse<VisitResponse> visitsPage(
            @PathVariable("petId") @Positive Long petId,
            @AuthenticationPrincipal AuthenticatedUser caller,
            @ParameterObject @PageableDefault(
                    size = PageResponse.DEFAULT_PAGE_SIZE,
                    sort = ClinicService.DEFAULT_SORT_PROPERTY,
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return clinicService.visitsPage(petId, caller, pageable);
    }
}
