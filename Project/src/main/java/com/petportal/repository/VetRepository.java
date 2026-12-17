package com.petportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.petportal.model.Vet;

public interface VetRepository extends JpaRepository<Vet, Long> {
}
