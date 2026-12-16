package com.petportal.vaccination;

import com.petportal.pet.Pet;
import com.petportal.pet.PetSpecies;
import com.petportal.vaccination.VaccineScheduleStrategy.VaccineDose;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/** Context for the Strategy pattern: picks the right schedule for a pet's species. Spring injects every strategy. */
@Service
public class VaccineScheduleService {

    private final Map<PetSpecies, VaccineScheduleStrategy> strategies;

    public VaccineScheduleService(List<VaccineScheduleStrategy> strategyBeans) {
        this.strategies = strategyBeans.stream()
                .collect(Collectors.toUnmodifiableMap(VaccineScheduleStrategy::species, Function.identity()));
    }

    public List<VaccineDose> plannedFor(Pet pet) {
        VaccineScheduleStrategy strategy = strategies.get(pet.getSpecies());
        if (strategy == null) {
            throw new IllegalStateException("No vaccine schedule configured for " + pet.getSpecies());
        }
        return strategy.plannedDoses(pet.getBirthDate());
    }
}
