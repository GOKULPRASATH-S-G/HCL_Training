package com.petportal.clinic;

import com.petportal.clinic.dto.ClinicDtos.AppointmentResponse;
import com.petportal.clinic.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.clinic.dto.ClinicDtos.RecordVisitRequest;
import com.petportal.clinic.dto.ClinicDtos.UpdateAppointmentRequest;
import com.petportal.clinic.dto.ClinicDtos.VisitResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClinicController {

    private final ClinicService clinicService;

    public ClinicController(ClinicService clinicService) {
        this.clinicService = clinicService;
    }

    /** FR5: owner books a vet appointment. */
    @Operation(summary = "Book a vet appointment for an owned pet")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Appointment booked"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error"),
            @ApiResponse(responseCode = "403", description = "Caller does not own the pet"),
            @ApiResponse(responseCode = "404", description = "Pet or vet not found"),
            @ApiResponse(responseCode = "409", description = "Vet already booked for that slot")
    })
    @PostMapping("/api/v1/appointments")
    public ResponseEntity<AppointmentResponse> book(@Valid @RequestBody BookAppointmentRequest request) {
        AppointmentResponse created = clinicService.book(request);
        return ResponseEntity.created(URI.create("/api/v1/appointments/" + created.id())).body(created);
    }

    @Operation(summary = "Reschedule an existing vet appointment")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Appointment rescheduled"),
            @ApiResponse(responseCode = "400", description = "Invalid appointment ID or request body"),
            @ApiResponse(responseCode = "404", description = "Appointment not found"),
            @ApiResponse(responseCode = "409", description = "Vet already booked for that slot")
    })
    @PutMapping("/api/v1/appointments/{id}")
    public AppointmentResponse reschedule(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAppointmentRequest request) {
        return clinicService.reschedule(id, request);
    }

    @Operation(summary = "Cancel and delete a vet appointment")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Appointment cancelled"),
            @ApiResponse(responseCode = "400", description = "Invalid appointment ID"),
            @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    @DeleteMapping("/api/v1/appointments/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        clinicService.cancelAppointment(id);
        return ResponseEntity.noContent().build();
    }

    /** FR6: vet records a medical visit. */
    @Operation(summary = "Record medical visit notes for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Visit recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body"),
            @ApiResponse(responseCode = "404", description = "Pet or vet not found")
    })
    @PostMapping("/api/v1/pets/{petId}/visits")
    public ResponseEntity<VisitResponse> recordVisit(@PathVariable Long petId,
            @Valid @RequestBody RecordVisitRequest request) {
        VisitResponse created = clinicService.recordVisit(petId, request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + petId + "/visits/" + created.id())).body(created);
    }

    @Operation(summary = "List visit history for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Visit history returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @GetMapping("/api/v1/pets/{petId}/visits")
    public List<VisitResponse> visits(@PathVariable Long petId) {
        return clinicService.visits(petId);
    }

    @Operation(summary = "List paginated visit history for a pet")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of visit records returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or pagination parameter"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @GetMapping("/api/v1/pets/{petId}/visits/page")
    public Page<VisitResponse> visitsPage(
            @PathVariable Long petId,
            @PageableDefault(size = 20, sort = "visitedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return clinicService.visitsPage(petId, pageable);
    }
}
