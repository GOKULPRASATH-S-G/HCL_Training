package com.petportal.vaccination;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {

    List<Vaccination> findByNextDueOnBetweenAndReminderSentAtIsNull(LocalDate from, LocalDate to);
}
