package com.petportal.clinic;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRecordRepository extends JpaRepository<VisitRecord, Long> {

    List<VisitRecord> findByPetIdOrderByVisitedAtDesc(Long petId);

    Page<VisitRecord> findByPetId(Long petId, Pageable pageable);

    boolean existsByPetId(Long petId);
}
