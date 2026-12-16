package com.petportal.vaccination;

import com.petportal.pet.PetSpecies;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DogVaccineScheduleStrategy extends AbstractVaccineScheduleStrategy {

    @Override
    public PetSpecies species() {
        return PetSpecies.DOG;
    }

    @Override
    protected List<DoseTemplate> templates() {
        return List.of(
                new DoseTemplate("DHPP", 1, 8),
                new DoseTemplate("DHPP", 2, 12),
                new DoseTemplate("DHPP", 3, 16),
                new DoseTemplate("Rabies", 1, 16));
    }
}
