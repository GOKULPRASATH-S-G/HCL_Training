package com.petportal.seed;

import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.AppUser;
import com.petportal.repository.AppUserRepository;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Development-only demo users for X-Demo-User role selection (not authentication). */
@Component
@Profile("dev")
public class UserSeeder {

    private static final Logger log = LoggerFactory.getLogger(UserSeeder.class);

    private final AppUserRepository appUserRepository;
    private final ShelterRepository shelterRepository;
    private final VetRepository vetRepository;

    public UserSeeder(AppUserRepository appUserRepository, ShelterRepository shelterRepository,
            VetRepository vetRepository) {
        this.appUserRepository = appUserRepository;
        this.shelterRepository = shelterRepository;
        this.vetRepository = vetRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDemoUsers() {
        if (appUserRepository.count() > 0) {
            return;
        }
        Shelter firstShelter = shelterRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Expected DevDataSeeder shelter before UserSeeder"));
        Vet firstVet = vetRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Expected DevDataSeeder vet before UserSeeder"));

        List<AppUser> demoUsers = List.of(
                new AppUser("admin@petportal.local", "Portal Admin", Role.ADMIN, null, null),
                new AppUser("staff@petportal.local", "Shelter Staff", Role.SHELTER_STAFF, null, firstShelter),
                new AppUser("vet@petportal.local", "Dr. Asha Menon", Role.VETERINARIAN, firstVet, null),
                new AppUser("asha@example.com", "Asha Raman", Role.ADOPTER, null, null));

        for (AppUser user : demoUsers) {
            AppUser saved = appUserRepository.save(user);
            log.info("Seeded demo user: email={}, role={}", saved.getEmail(), saved.getRole());
        }
    }
}
