package com.petportal.vaccination;

import static org.assertj.core.api.Assertions.assertThat;

import com.petportal.vaccination.VaccineScheduleStrategy.VaccineDose;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class VaccineScheduleStrategyTest {

    private static final LocalDate BIRTH = LocalDate.of(2026, 1, 1);

    @Test
    void dogScheduleStartsAtEightWeeksAndIsSortedByDueDate() {
        List<VaccineDose> doses = new DogVaccineScheduleStrategy().plannedDoses(BIRTH);

        assertThat(doses).hasSize(4);
        assertThat(doses.get(0).dueOn()).isEqualTo(BIRTH.plusWeeks(8));
        assertThat(doses).isSortedAccordingTo(Comparator.comparing(VaccineDose::dueOn));
    }

    @Test
    void catScheduleUsesTheCatProtocol() {
        List<VaccineDose> doses = new CatVaccineScheduleStrategy().plannedDoses(BIRTH);

        assertThat(doses).extracting(VaccineDose::vaccineName).contains("FVRCP", "Rabies");
        assertThat(doses).hasSize(4);
    }
}
