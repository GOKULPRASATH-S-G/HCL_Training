package com.petportal.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.RefreshTokenRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class IdentityPersistenceTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Test
    void appUserRefreshTokenAndLinkedOwnerPersistCorrectly() {
        String email = "identity-" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        AppUser savedUser = appUserRepository.save(new AppUser(
                email.toUpperCase(),
                "$2a$10$examplebcryptpasswordhash000000000000000000000000000",
                "Identity Adopter",
                "+91 98765 00000",
                Role.ADOPTER));

        assertThat(savedUser.getEmail()).isEqualTo(email);
        assertThat(savedUser.isEnabled()).isTrue();
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(appUserRepository.existsByEmailIgnoreCase(email.toUpperCase())).isTrue();
        assertThat(appUserRepository.findByEmailIgnoreCase(email)).isPresent();

        Owner linkedOwner = ownerRepository.save(
                new Owner(savedUser.getFullName(), savedUser.getEmail(), savedUser.getPhone(), savedUser));
        assertThat(ownerRepository.findByUserId(savedUser.getId()))
                .isPresent()
                .get()
                .extracting(Owner::getId)
                .isEqualTo(linkedOwner.getId());

        String hash = UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
        Instant now = Instant.now();
        RefreshToken token = refreshTokenRepository.save(
                new RefreshToken(savedUser, hash, now.plus(7, ChronoUnit.DAYS)));

        RefreshToken loaded = refreshTokenRepository.findByTokenHash(hash).orElseThrow();
        assertThat(loaded.isActive(now)).isTrue();
        assertThat(loaded.isActive(now.plus(8, ChronoUnit.DAYS))).isFalse();

        loaded.revoke();
        assertThat(loaded.isRevoked()).isTrue();
        assertThat(loaded.isActive(now)).isFalse();
    }
}
