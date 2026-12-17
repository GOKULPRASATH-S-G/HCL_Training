package com.petportal.repository;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import com.petportal.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByVetIdAndScheduledAt(Long vetId, Instant scheduledAt);

    boolean existsByVetIdAndScheduledAtAndIdNot(Long vetId, Instant scheduledAt, Long id);

    boolean existsByPetId(Long petId);
}
