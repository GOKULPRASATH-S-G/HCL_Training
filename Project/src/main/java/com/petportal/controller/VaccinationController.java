package com.petportal.controller;

import com.petportal.common.web.AllowedRoles;
import com.petportal.model.Role;
import com.petportal.strategy.VaccineScheduleStrategy.VaccineDose;
import com.petportal.dto.VaccinationDtos.RecordVaccinationRequest;
import com.petportal.dto.VaccinationDtos.UpdateVaccinationRequest;
import com.petportal.dto.VaccinationDtos.VaccinationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.petportal.service.VaccinationService;

@RestController
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    /** FR6: vet records a vaccine dose. */
    @Operation(summary = "Record a vaccination dose for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vaccination recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body"),
            @ApiResponse(responseCode = "404", description = "Pet or vet not found")
    })
    @PostMapping("/api/v1/pets/{petId}/vaccinations")
    @AllowedRoles({Role.VETERINARIAN, Role.ADMIN})
    public ResponseEntity<VaccinationResponse> record(@PathVariable("petId") Long petId,
            @Valid @RequestBody RecordVaccinationRequest request) {
        VaccinationResponse created = vaccinationService.record(petId, request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + petId + "/vaccinations/" + created.id()))
                .body(created);
    }

    /** The species-specific planned protocol (Strategy pattern). */
    @Operation(summary = "Get planned vaccination schedule for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Planned schedule returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @GetMapping("/api/v1/pets/{petId}/vaccination-schedule")
    @AllowedRoles({Role.VETERINARIAN, Role.ADMIN})
    public List<VaccineDose> schedule(@PathVariable("petId") Long petId) {
        return vaccinationService.schedule(petId);
    }

    @Operation(summary = "Correct a vaccination record for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vaccination updated"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID, vaccination ID, or request body"),
            @ApiResponse(responseCode = "404", description = "Pet or vaccination not found")
    })
    @PutMapping("/api/v1/pets/{petId}/vaccinations/{id}")
    @AllowedRoles({Role.VETERINARIAN, Role.ADMIN})
    public VaccinationResponse update(
            @PathVariable("petId") Long petId,
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateVaccinationRequest request) {
        return vaccinationService.update(petId, id, request);
    }

    @Operation(summary = "Delete an erroneous vaccination record for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Vaccination deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or vaccination ID"),
            @ApiResponse(responseCode = "404", description = "Pet or vaccination not found")
    })
    @DeleteMapping("/api/v1/pets/{petId}/vaccinations/{id}")
    @AllowedRoles({Role.VETERINARIAN, Role.ADMIN})
    public ResponseEntity<Void> delete(@PathVariable("petId") Long petId, @PathVariable("id") Long id) {
        vaccinationService.delete(petId, id);
        return ResponseEntity.noContent().build();
    }
}
