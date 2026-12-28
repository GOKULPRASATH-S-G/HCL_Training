package com.petportal.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import com.petportal.model.PetSpecies;
import com.petportal.strategy.VaccineScheduleStrategy.VaccineDose;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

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

    @ParameterizedTest
    @MethodSource("strategies")
    void everyDoseIsOnOrAfterBirthDate(VaccineScheduleStrategy strategy) {
        List<VaccineDose> doses = strategy.plannedDoses(BIRTH);

        assertThat(doses).isNotEmpty();
        assertThat(doses).allSatisfy(dose -> assertThat(dose.dueOn()).isAfterOrEqualTo(BIRTH));
    }

    @ParameterizedTest
    @MethodSource("speciesProtocols")
    void eachPetSpeciesMapsToExpectedPrimaryVaccine(PetSpecies species, VaccineScheduleStrategy strategy, String primary) {
        assertThat(strategy.species()).isEqualTo(species);
        assertThat(strategy.plannedDoses(BIRTH))
                .extracting(VaccineDose::vaccineName)
                .contains(primary);
    }

    private static Stream<VaccineScheduleStrategy> strategies() {
        return Stream.of(new DogVaccineScheduleStrategy(), new CatVaccineScheduleStrategy());
    }

    private static Stream<Arguments> speciesProtocols() {
        return Stream.of(
                Arguments.of(PetSpecies.DOG, new DogVaccineScheduleStrategy(), "DHPP"),
                Arguments.of(PetSpecies.CAT, new CatVaccineScheduleStrategy(), "FVRCP")
        );
    }
}
