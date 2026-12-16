package com.petportal.clinic;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByVetIdAndScheduledAt(Long vetId, Instant scheduledAt);
}
