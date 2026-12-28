package com.petportal.strategy;

import com.petportal.model.PetSpecies;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

/**
 * Strategy pattern: each species has its own vaccination protocol.
 * The schedules are illustrative teaching data; a real clinic's protocol is authoritative.
 */
public interface VaccineScheduleStrategy {

    PetSpecies species();

    List<VaccineDose> plannedDoses(LocalDate birthDate);

    @Schema(description = "Planned vaccination dose entry")
    record VaccineDose(
            @Schema(description = "Vaccine name", example = "DHPP") String vaccineName,
            @Schema(description = "Sequential dose number", example = "1") int doseNumber,
            @Schema(description = "Recommended due date in yyyy-MM-dd format", example = "2026-03-01") LocalDate dueOn) {
    }
}
