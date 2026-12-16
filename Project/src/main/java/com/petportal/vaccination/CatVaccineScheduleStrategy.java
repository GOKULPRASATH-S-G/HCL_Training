package com.petportal.vaccination;

import com.petportal.pet.PetSpecies;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CatVaccineScheduleStrategy extends AbstractVaccineScheduleStrategy {

    @Override
    public PetSpecies species() {
        return PetSpecies.CAT;
    }

    @Override
    protected List<DoseTemplate> templates() {
        return List.of(
                new DoseTemplate("FVRCP", 1, 8),
                new DoseTemplate("FVRCP", 2, 12),
                new DoseTemplate("FVRCP", 3, 16),
                new DoseTemplate("Rabies", 1, 12));
    }
}
