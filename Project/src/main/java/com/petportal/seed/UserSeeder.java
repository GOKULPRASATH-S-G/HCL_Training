package com.petportal.seed;

import com.petportal.model.AppUser;
import com.petportal.model.Owner;
import com.petportal.model.Role;
import com.petportal.model.Shelter;
import com.petportal.model.Vet;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.ShelterRepository;
import com.petportal.repository.VetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Development-only seeded users for all four roles with a linked adopter Owner. */
@Component
@Profile("dev")
public class UserSeeder {

    private static final Logger log = LoggerFactory.getLogger(UserSeeder.class);
    private static final String UNSET_HASH_PREFIX = "$2a$10$unsetphase2placeholderhash";

    private final AppUserRepository appUserRepository;
    private final OwnerRepository ownerRepository;
    private final ShelterRepository shelterRepository;
    private final VetRepository vetRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedPassword;

    public UserSeeder(
            AppUserRepository appUserRepository,
            OwnerRepository ownerRepository,
            ShelterRepository shelterRepository,
            VetRepository vetRepository,
            PasswordEncoder passwordEncoder,
            @Value("${DEV_SEED_PASSWORD:}") String seedPassword) {
        if (seedPassword == null || seedPassword.isBlank()) {
            throw new IllegalStateException("DEV_SEED_PASSWORD must be set when the dev profile is active");
        }
        this.appUserRepository = appUserRepository;
        this.ownerRepository = ownerRepository;
        this.shelterRepository = shelterRepository;
        this.vetRepository = vetRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedPassword = seedPassword;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDemoUsers() {
        Shelter firstShelter = shelterRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Expected DevDataSeeder shelter before UserSeeder"));
        Vet firstVet = vetRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Expected DevDataSeeder vet before UserSeeder"));

        String encodedPassword = passwordEncoder.encode(seedPassword);

        ensureSeedUser("admin@petportal.local", "Portal Admin", Role.ADMIN, encodedPassword, null, null);
        ensureSeedUser("staff@petportal.local", "Shelter Staff", Role.SHELTER_STAFF, encodedPassword, null, firstShelter);
        ensureSeedUser("vet@petportal.local", "Dr. Asha Menon", Role.VETERINARIAN, encodedPassword, firstVet, null);
        AppUser adopter = ensureSeedUser("adopter@petportal.local", "Asha Raman", Role.ADOPTER, encodedPassword, null, null);

        if (ownerRepository.findByUserId(adopter.getId()).isEmpty()) {
            Owner linked = ownerRepository.findByEmailIgnoreCase(adopter.getEmail())
                    .map(existing -> {
                        existing.setUser(adopter);
                        return ownerRepository.save(existing);
                    })
                    .orElseGet(() -> ownerRepository.save(
                            new Owner(adopter.getFullName(), adopter.getEmail(), adopter.getPhone(), adopter)));
            log.info("Linked adopter AppUser {} to Owner {}", adopter.getId(), linked.getId());
        }
    }

    private AppUser ensureSeedUser(String email, String fullName, Role role,
            String encodedPassword, Vet vet, Shelter shelter) {
        return appUserRepository.findByEmailIgnoreCase(email)
                .map(existing -> {
                    if (existing.getPasswordHash().startsWith(UNSET_HASH_PREFIX)) {
                        existing.updatePasswordHash(encodedPassword);
                        return appUserRepository.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> {
                    AppUser user = new AppUser(email, encodedPassword, fullName, null, role);
                    user.updateDetails(email, fullName, role, vet, shelter);
                    AppUser saved = appUserRepository.save(user);
                    log.info("Seeded dev user: userId={}, role={}", saved.getId(), saved.getRole());
                    return saved;
                });
    }
}
