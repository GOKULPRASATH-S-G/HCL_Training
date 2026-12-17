package com.petportal.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.PetStatus;

public interface PetRepository extends JpaRepository<Pet, Long> {

    /** Parameterised JPQL (OWASP A03). Null filters are ignored. Pagination comes from Pageable (NFR-04). */
    @EntityGraph(attributePaths = {"traits"})
    @Query("""
            select p from Pet p
            where (:species is null or p.species = :species)
              and (:status is null or p.status = :status)
            """)
    Page<Pet> search(@Param("species") PetSpecies species,
                     @Param("status") PetStatus status,
                     Pageable pageable);
}
