package com.petportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.petportal.model.Shelter;

public interface ShelterRepository extends JpaRepository<Shelter, Long> {
}
