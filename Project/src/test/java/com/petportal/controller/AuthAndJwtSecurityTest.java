package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.config.JwtProperties;
import com.petportal.config.SecurityConfig;
import com.petportal.model.AppUser;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.RefreshToken;
import com.petportal.model.Role;
import com.petportal.model.Shelter;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.PetRepository;
import com.petportal.repository.RefreshTokenRepository;
import com.petportal.repository.ShelterRepository;
import com.petportal.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndJwtSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Test
    void jwtPropertiesRejectsSecretShorterThan32Characters() {
        assertThatThrownBy(() -> new JwtProperties("short-secret", Duration.ofMinutes(15), Duration.ofDays(7)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 32 characters");
    }

    @Test
    void registerCreatesAdopterWithLinkedOwnerAndRejectsDuplicateOrWeakPassword() throws Exception {
        String email = "reg-" + UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "Password1",
                                  "fullName": "Neha Sharma",
                                  "phone": "+91 98765 12345",
                                  "role": "ADMIN"
                                }
                                """.formatted(email.toUpperCase())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/auth/me"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value("Neha Sharma"))
                .andExpect(jsonPath("$.role").value("ADOPTER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        AppUser savedUser = appUserRepository.findByEmailIgnoreCase(email).orElseThrow();
        assertThat(savedUser.getRole()).isEqualTo(Role.ADOPTER);
        assertThat(savedUser.getPasswordHash()).startsWith("$2");
        assertThat(ownerRepository.findByUserId(savedUser.getId())).isPresent();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "Password1",
                                  "fullName": "Duplicate"
                                }
                                """.formatted(email)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "weak-%s@example.com",
                                  "password": "onlyletters",
                                  "fullName": "Weak Pass"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void loginMeRefreshRotationReuseDetectionAndLogoutWork() throws Exception {
        String email = "flow-" + UUID.randomUUID() + "@example.com";
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "Password1",
                                  "fullName": "Rohan Das"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated());

        // Unknown email and wrong password return identical 401 message
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"unknown-%s@example.com","password":"Password1"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"WrongPass9"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));

        // Valid login
        String loginBody = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Password1"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        JsonNode tokens = objectMapper.readTree(loginBody);
        String accessToken = tokens.get("accessToken").asText();
        String refresh1 = tokens.get("refreshToken").asText();

        // /me returns profile without passwordHash
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value("Rohan Das"))
                .andExpect(jsonPath("$.role").value("ADOPTER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // Rotate refresh1 -> refresh2
        String refreshBody = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refresh1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        JsonNode rotated = objectMapper.readTree(refreshBody);
        String access2 = rotated.get("accessToken").asText();
        String refresh2 = rotated.get("refreshToken").asText();
        assertThat(refresh2).isNotEqualTo(refresh1);

        // Reusing revoked refresh1 returns 401 AND revokes all active tokens (including refresh2)
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refresh1)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refresh2)))
                .andExpect(status().isUnauthorized());

        // Expired refresh token returns 401
        AppUser user = appUserRepository.findByEmailIgnoreCase(email).orElseThrow();
        String expiredRaw = "expired-" + UUID.randomUUID();
        refreshTokenRepository.save(new RefreshToken(
                user, sha256Hex(expiredRaw), Instant.now().minus(1, ChronoUnit.MINUTES)));
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(expiredRaw)))
                .andExpect(status().isUnauthorized());

        // Fresh login then logout revokes token (and unknown token also yields 204 when authenticated)
        String login2 = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Password1"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String refresh3 = objectMapper.readTree(login2).get("refreshToken").asText();

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refresh3)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + access2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refresh3)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + access2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"does-not-exist"}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refresh3)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void disabledUserCannotLogIn() throws Exception {
        String email = "disabled-" + UUID.randomUUID() + "@example.com";
        AppUser disabled = new AppUser(
                email, passwordEncoder.encode("Password1"), "Disabled User", null, Role.ADOPTER);
        disabled.setEnabled(false);
        appUserRepository.save(disabled);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Password1"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    @Test
    void authorizationMatrixProblemDetailsAndApplicationOwnershipWork() throws Exception {
        AppUser staff = appUserRepository.save(
                new AppUser("matrix-staff-" + UUID.randomUUID() + "@petportal.local",
                        "Staff", Role.SHELTER_STAFF, null, null));
        AppUser adopterA = appUserRepository.save(
                new AppUser("matrix-a-" + UUID.randomUUID() + "@example.com",
                        "Adopter A", Role.ADOPTER, null, null));
        AppUser adopterB = appUserRepository.save(
                new AppUser("matrix-b-" + UUID.randomUUID() + "@example.com",
                        "Adopter B", Role.ADOPTER, null, null));

        Shelter shelter = shelterRepository.save(new Shelter("Matrix Shelter", "Chennai"));
        Pet pet = petRepository.save(new Pet("MatrixPup", PetSpecies.DOG, "Indie",
                LocalDate.of(2023, 6, 1), null, Set.of("friendly"), shelter));

        // Public GET /api/v1/pets/** without token
        mockMvc.perform(get("/api/v1/pets"))
                .andExpect(status().isOk());

        // Missing/tampered token -> 401 ProblemDetail
        mockMvc.perform(get("/api/v1/reports/adoptions/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value(SecurityConfig.UNAUTHORIZED_TYPE))
                .andExpect(jsonPath("$.title").value("Authentication required"))
                .andExpect(jsonPath("$.detail").value("A valid access token is required."));

        // Wrong role -> 403 ProblemDetail without echoing caller identity/role
        String forbiddenBody = mockMvc.perform(get("/api/v1/reports/adoptions/summary")
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(adopterA)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value(SecurityConfig.FORBIDDEN_TYPE))
                .andExpect(jsonPath("$.title").value("Access denied"))
                .andReturn().getResponse().getContentAsString();
        assertThat(forbiddenBody).doesNotContain(adopterA.getEmail()).doesNotContain("ADOPTER");

        // Adopter A submits an application; owning adopter + staff can GET /{id}, Adopter B gets 403
        String appBody = mockMvc.perform(post("/api/v1/adoptions")
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(adopterA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"petId": %d, "homeDescription": "Sunny balcony apartment"}
                                """.formatted(pet.getId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long appId = objectMapper.readTree(appBody).get("id").asLong();

        mockMvc.perform(get("/api/v1/adoptions/{id}", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(adopterA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(appId));

        mockMvc.perform(get("/api/v1/adoptions/{id}", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(staff)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/adoptions/{id}", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(adopterB)))
                .andExpect(status().isForbidden());

        // Staff approves application -> owning adopter can view certificate, other adopter gets 403
        mockMvc.perform(post("/api/v1/adoptions/{id}/review", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(staff)))
                .andExpect(status().isOk());
        String visitTime = Instant.now().plus(2, ChronoUnit.DAYS).toString();
        mockMvc.perform(post("/api/v1/adoptions/{id}/home-visits", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(staff))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduledAt\":\"" + visitTime + "\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/adoptions/{id}/approve", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(staff)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/adoptions/{id}/certificate", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(adopterA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.petName").value("MatrixPup"));

        mockMvc.perform(get("/api/v1/adoptions/{id}/certificate", appId)
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(adopterB)))
                .andExpect(status().isForbidden());
    }

    private String sha256Hex(String rawToken) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(rawToken.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }
}
