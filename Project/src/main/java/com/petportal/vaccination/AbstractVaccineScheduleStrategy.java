package com.petportal.vaccination;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Template method: subclasses only describe their dose templates; dates are computed here with streams. */
public abstract class AbstractVaccineScheduleStrategy implements VaccineScheduleStrategy {

    protected record DoseTemplate(String vaccineName, int doseNumber, int ageInWeeks) {
    }

    protected abstract List<DoseTemplate> templates();

    @Override
    public List<VaccineDose> plannedDoses(LocalDate birthDate) {
        return templates().stream()
                .map(template -> new VaccineDose(
                        template.vaccineName(),
                        template.doseNumber(),
                        birthDate.plusWeeks(template.ageInWeeks())))
                .sorted(Comparator.comparing(VaccineDose::dueOn))
                .toList();
    }
}
