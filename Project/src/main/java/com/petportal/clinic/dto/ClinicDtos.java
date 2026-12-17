package com.petportal.clinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class ClinicDtos {

    private ClinicDtos() {
    }

    public record BookAppointmentRequest(
            @Schema(example = "1") @NotNull Long petId,
            @Schema(example = "1") @NotNull Long ownerId,
            @Schema(example = "1") @NotNull Long vetId,
            @Schema(example = "2027-01-10T09:30:00Z") @NotNull @Future Instant scheduledAt,
            @Schema(example = "Annual wellness checkup") @NotBlank @Size(max = 500) String reason) {
    }

    public record UpdateAppointmentRequest(
            @Schema(example = "2027-01-10T09:30:00Z") @NotNull @Future Instant scheduledAt,
            @Schema(example = "Annual wellness checkup") @NotBlank @Size(max = 500) String reason) {
    }

    public record AppointmentResponse(Long id, Long petId, Long vetId, Instant scheduledAt, String reason) {
    }

    public record RecordVisitRequest(
            @Schema(example = "1") @NotNull Long vetId,
            @Schema(example = "Healthy weight and clear lungs") @NotBlank @Size(max = 4000) String notes) {
    }

    public record VisitResponse(Long id, Long petId, Long vetId, String notes, Instant visitedAt) {
    }
}
