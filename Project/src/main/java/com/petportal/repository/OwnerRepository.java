package com.petportal.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.petportal.model.Owner;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByEmailIgnoreCase(String email);

    Optional<Owner> findByUserId(Long userId);
}
