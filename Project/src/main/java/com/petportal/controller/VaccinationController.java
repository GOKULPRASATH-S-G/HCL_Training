package com.petportal.controller;

import com.petportal.strategy.VaccineScheduleStrategy.VaccineDose;
import com.petportal.dto.VaccinationDtos.RecordVaccinationRequest;
import com.petportal.dto.VaccinationDtos.UpdateVaccinationRequest;
import com.petportal.dto.VaccinationDtos.VaccinationResponse;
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
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.petportal.service.VaccinationService;

@Tag(name = "Vaccinations", description = "Vaccination recording, correction, deletion, and species-specific schedules")
@RestController
@Validated
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    /** FR6: vet records a vaccine dose. */
    @Operation(
            summary = "Record a vaccination dose for a pet",
            description = "Allowed roles: VETERINARIAN, ADMIN. Records an administered dose and returns the created "
                    + "VaccinationResponse with a Location header.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Record Rabies vaccination",
                                    value = """
                                            {
                                              "vetId": 1,
                                              "vaccineName": "Rabies",
                                              "administeredOn": "2026-12-01",
                                              "nextDueOn": "2027-12-01"
                                            }
                                            """))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vaccination recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID, date rule, or request body",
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
    @PostMapping("/api/v1/pets/{petId}/vaccinations")
    @PreAuthorize("hasAnyRole('VETERINARIAN', 'ADMIN')")
    public ResponseEntity<VaccinationResponse> record(@PathVariable("petId") @Positive Long petId,
            @Valid @RequestBody RecordVaccinationRequest request) {
        VaccinationResponse created = vaccinationService.record(petId, request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + petId + "/vaccinations/" + created.id()))
                .body(created);
    }

    /** The species-specific planned protocol (Strategy pattern). */
    @Operation(
            summary = "Get planned vaccination schedule for a pet",
            description = "Allowed roles: any authenticated user (ADMIN, SHELTER_STAFF, VETERINARIAN, ADOPTER). "
                    + "Returns the species-specific list of planned VaccineDose items.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Planned schedule returned"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive pet ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/api/v1/pets/{petId}/vaccination-schedule")
    @PreAuthorize("isAuthenticated()")
    public List<VaccineDose> schedule(@PathVariable("petId") @Positive Long petId) {
        return vaccinationService.schedule(petId);
    }

    @Operation(
            summary = "Correct a vaccination record for a pet",
            description = "Allowed roles: VETERINARIAN, ADMIN. Updates vaccine details, clears reminderSentAt if "
                    + "nextDueOn changes, and returns the updated VaccinationResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vaccination updated"),
            @ApiResponse(responseCode = "400", description = "Invalid ID, date rule, or request body",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet or vaccination not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/api/v1/pets/{petId}/vaccinations/{id}")
    @PreAuthorize("hasAnyRole('VETERINARIAN', 'ADMIN')")
    public VaccinationResponse update(
            @PathVariable("petId") @Positive Long petId,
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody UpdateVaccinationRequest request) {
        return vaccinationService.update(petId, id, request);
    }

    @Operation(
            summary = "Delete an erroneous vaccination record for a pet",
            description = "Allowed roles: VETERINARIAN, ADMIN. Removes the vaccination record belonging to the pet and "
                    + "returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Vaccination deleted", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet or vaccination not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/api/v1/pets/{petId}/vaccinations/{id}")
    @PreAuthorize("hasAnyRole('VETERINARIAN', 'ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable("petId") @Positive Long petId,
            @PathVariable("id") @Positive Long id) {
        vaccinationService.delete(petId, id);
        return ResponseEntity.noContent().build();
    }
}
