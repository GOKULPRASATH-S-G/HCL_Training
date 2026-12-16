package com.petportal.vaccination;

import com.petportal.pet.PetSpecies;
import java.time.LocalDate;
import java.util.List;

/**
 * Strategy pattern: each species has its own vaccination protocol.
 * The schedules are illustrative teaching data; a real clinic's protocol is authoritative.
 */
public interface VaccineScheduleStrategy {

    PetSpecies species();

    List<VaccineDose> plannedDoses(LocalDate birthDate);

    record VaccineDose(String vaccineName, int doseNumber, LocalDate dueOn) {
    }
}
