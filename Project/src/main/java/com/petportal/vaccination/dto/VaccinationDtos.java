package com.petportal.vaccination.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;

public final class VaccinationDtos {

    private VaccinationDtos() {
    }

    public record RecordVaccinationRequest(
            @Schema(example = "1") @NotNull Long vetId,
            @Schema(example = "DHPP") @NotBlank @Size(max = 120) String vaccineName,
            @Schema(example = "2026-12-01") @NotNull @PastOrPresent LocalDate administeredOn,
            @Schema(example = "2027-12-01") LocalDate nextDueOn) {

        /** Class-level rule: the next due date cannot come before the dose was given. */
        @AssertTrue(message = "nextDueOn must be on or after administeredOn")
        public boolean isNextDueOnValid() {
            return nextDueOn == null || administeredOn == null || !nextDueOn.isBefore(administeredOn);
        }
    }

    public record UpdateVaccinationRequest(
            @Schema(example = "DHPP") @NotBlank @Size(max = 120) String vaccineName,
            @Schema(example = "2026-12-01") @NotNull @PastOrPresent LocalDate administeredOn,
            @Schema(example = "2027-12-01") LocalDate nextDueOn) {

        /** Class-level rule: the next due date cannot come before the dose was given. */
        @AssertTrue(message = "nextDueOn must be on or after administeredOn")
        public boolean isNextDueOnValid() {
            return nextDueOn == null || administeredOn == null || !nextDueOn.isBefore(administeredOn);
        }
    }

    public record VaccinationResponse(
            Long id,
            Long petId,
            String vaccineName,
            LocalDate administeredOn,
            LocalDate nextDueOn,
            Instant reminderSentAt) {
    }
}
