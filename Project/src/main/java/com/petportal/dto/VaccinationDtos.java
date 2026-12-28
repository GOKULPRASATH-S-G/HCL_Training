package com.petportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;

public final class VaccinationDtos {

    private VaccinationDtos() {
    }

    @Schema(description = "Request payload to record a vaccination dose")
    public record RecordVaccinationRequest(
            @Schema(description = "Positive identifier of the administering veterinarian", example = "1")
            @NotNull @Positive Long vetId,
            @Schema(description = "Vaccine name", example = "DHPP")
            @NotBlank @Size(max = 120) String vaccineName,
            @Schema(description = "Date administered in yyyy-MM-dd format (cannot be in the future)",
                    example = "2026-12-01")
            @NotNull @PastOrPresent LocalDate administeredOn,
            @Schema(description = "Optional next due date in yyyy-MM-dd format (must be on or after administeredOn)",
                    example = "2027-12-01")
            LocalDate nextDueOn) {

        /** Class-level rule: the next due date cannot come before the dose was given. */
        @AssertTrue(message = "nextDueOn must be on or after administeredOn")
        @Schema(hidden = true)
        public boolean isNextDueOnValid() {
            return nextDueOn == null || administeredOn == null || !nextDueOn.isBefore(administeredOn);
        }
    }

    @Schema(description = "Request payload to correct an existing vaccination record")
    public record UpdateVaccinationRequest(
            @Schema(description = "Corrected vaccine name", example = "DHPP Booster")
            @NotBlank @Size(max = 120) String vaccineName,
            @Schema(description = "Corrected administration date in yyyy-MM-dd format (cannot be in the future)",
                    example = "2026-12-01")
            @NotNull @PastOrPresent LocalDate administeredOn,
            @Schema(description = "Corrected next due date in yyyy-MM-dd format (must be on or after administeredOn)",
                    example = "2027-12-01")
            LocalDate nextDueOn) {

        /** Class-level rule: the next due date cannot come before the dose was given. */
        @AssertTrue(message = "nextDueOn must be on or after administeredOn")
        @Schema(hidden = true)
        public boolean isNextDueOnValid() {
            return nextDueOn == null || administeredOn == null || !nextDueOn.isBefore(administeredOn);
        }
    }

    @Schema(description = "Recorded vaccination dose response")
    public record VaccinationResponse(
            @Schema(description = "Unique vaccination identifier", example = "1") Long id,
            @Schema(description = "Pet identifier", example = "1") Long petId,
            @Schema(description = "Vaccine name", example = "DHPP") String vaccineName,
            @Schema(description = "Administration date in yyyy-MM-dd format", example = "2026-12-01")
            LocalDate administeredOn,
            @Schema(description = "Next due date in yyyy-MM-dd format", example = "2027-12-01")
            LocalDate nextDueOn,
            @Schema(description = "Reminder dispatch timestamp in ISO-8601 UTC format, or null if not yet sent",
                    example = "2027-11-25T08:00:00Z")
            Instant reminderSentAt) {
    }
}
