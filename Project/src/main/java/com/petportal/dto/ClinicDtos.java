package com.petportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class ClinicDtos {

    private ClinicDtos() {
    }

    @Schema(description = "Request payload for an owner to book a veterinary appointment")
    public record BookAppointmentRequest(
            @Schema(description = "Positive identifier of the owned pet", example = "1")
            @NotNull @Positive Long petId,
            @Schema(description = "Positive identifier of the veterinarian", example = "1")
            @NotNull @Positive Long vetId,
            @Schema(description = "Appointment date and time in ISO-8601 UTC format (must be in the future)",
                    example = "2027-01-10T09:30:00Z")
            @NotNull @Future Instant scheduledAt,
            @Schema(description = "Reason for the veterinary appointment", example = "Annual wellness checkup and weight review")
            @NotBlank @Size(max = 500) String reason) {
    }

    @Schema(description = "Request payload to reschedule a veterinary appointment")
    public record UpdateAppointmentRequest(
            @Schema(description = "New appointment timestamp in ISO-8601 UTC format (must be in the future)",
                    example = "2027-01-12T11:00:00Z")
            @NotNull @Future Instant scheduledAt,
            @Schema(description = "Updated appointment reason", example = "Follow-up wellness checkup")
            @NotBlank @Size(max = 500) String reason) {
    }

    @Schema(description = "Scheduled veterinary appointment details")
    public record AppointmentResponse(
            @Schema(description = "Unique appointment identifier", example = "1") Long id,
            @Schema(description = "Pet identifier", example = "1") Long petId,
            @Schema(description = "Veterinarian identifier", example = "1") Long vetId,
            @Schema(description = "Scheduled timestamp in ISO-8601 UTC format", example = "2027-01-10T09:30:00Z")
            Instant scheduledAt,
            @Schema(description = "Appointment reason", example = "Annual wellness checkup") String reason) {
    }

    @Schema(description = "Request payload for a veterinarian to record clinical visit notes")
    public record RecordVisitRequest(
            @Schema(description = "Positive identifier of the examining veterinarian", example = "1")
            @NotNull @Positive Long vetId,
            @Schema(description = "Clinical examination findings and care notes",
                    example = "Healthy weight (18.4 kg), clear heart and lungs, normal appetite.")
            @NotBlank @Size(max = 4000) String notes) {
    }

    @Schema(description = "Recorded medical visit summary")
    public record VisitResponse(
            @Schema(description = "Unique visit record identifier", example = "1") Long id,
            @Schema(description = "Pet identifier", example = "1") Long petId,
            @Schema(description = "Examining veterinarian identifier", example = "1") Long vetId,
            @Schema(description = "Clinical visit notes", example = "Healthy weight and clear lungs") String notes,
            @Schema(description = "Visit timestamp in ISO-8601 UTC format", example = "2026-12-20T11:45:00Z")
            Instant visitedAt) {
    }
}
