package com.petportal.adoption;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AdoptionApplicationRepository extends JpaRepository<AdoptionApplication, Long> {

    @Override
    @EntityGraph(attributePaths = {"homeVisits"})
    Page<AdoptionApplication> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"homeVisits"})
    Page<AdoptionApplication> findByStatus(ApplicationStatus status, Pageable pageable);

    List<AdoptionApplication> findByPetIdAndStatusIn(Long petId, Collection<ApplicationStatus> statuses);

    boolean existsByPetId(Long petId);

    /** Projection used by the statistics report, so reports do not load full entities. */
    @Query("""
            select a.status as status, p.shelter.name as shelterName, p.adoptionFee as fee
            from AdoptionApplication a join a.pet p
            """)
    List<ApplicationRow> findApplicationRows();

    interface ApplicationRow {
        ApplicationStatus getStatus();
        String getShelterName();
        BigDecimal getFee();
    }
}
