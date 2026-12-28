package com.petportal.shelter.repository;

import com.petportal.shelter.entity.Shelter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShelterRepository extends JpaRepository<Shelter, Long> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<Shelter> findByEmailIgnoreCase(String email);
    Page<Shelter> findByCityContainingIgnoreCase(String city, Pageable pageable);
}
