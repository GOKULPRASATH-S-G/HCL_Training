package com.petportal.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.petportal.model.Vaccination;

public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {

    List<Vaccination> findByNextDueOnBetweenAndReminderSentAtIsNull(LocalDate from, LocalDate to);

    Optional<Vaccination> findByIdAndPetId(Long id, Long petId);

    boolean existsByPetId(Long petId);
}
