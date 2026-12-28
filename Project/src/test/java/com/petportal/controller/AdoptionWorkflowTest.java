package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.model.Shelter;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.ShelterRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** End-to-end API test of FR1-FR4 plus the one-approved-adoption rule (NFR-P1). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdoptionWorkflowTest {

    private static final String TEST_PASSWORD = "Password1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void approvalBlocksFurtherAdoptionsAndRejectsOpenApplications() throws Exception {
        String staffBearer = createBcryptStaffAndLogin("wf-staff-" + UUID.randomUUID() + "@petportal.local");
        String firstBearer = registerAndLogin("wf-first-" + UUID.randomUUID() + "@example.com", "First Adopter");
        String secondBearer = registerAndLogin("wf-second-" + UUID.randomUUID() + "@example.com", "Second Adopter");
        String thirdBearer = registerAndLogin("wf-third-" + UUID.randomUUID() + "@example.com", "Third Adopter");

        long shelterId = shelterRepository.save(new Shelter("Test Shelter", "Chennai")).getId();
        long petId = send(post("/api/v1/pets")
                .header("Authorization", staffBearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Tester","species":"DOG","birthDate":"2023-01-01","shelterId":%d}
                        """.formatted(shelterId)), status().isCreated()).get("id").asLong();

        long firstId = send(post("/api/v1/adoptions")
                .header("Authorization", firstBearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson(petId)), status().isCreated()).get("id").asLong();
        long secondId = send(post("/api/v1/adoptions")
                .header("Authorization", secondBearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson(petId)), status().isCreated()).get("id").asLong();

        // Second adopter cannot read the first adopter's application -> 403.
        send(get("/api/v1/adoptions/{id}", firstId)
                .header("Authorization", secondBearer), status().isForbidden());

        send(post("/api/v1/adoptions/{id}/review", firstId)
                .header("Authorization", staffBearer), status().isOk());
        String visitTime = Instant.now().plus(3, ChronoUnit.DAYS).toString();
        send(post("/api/v1/adoptions/{id}/home-visits", firstId)
                .header("Authorization", staffBearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"scheduledAt\":\"" + visitTime + "\"}"), status().isOk());

        JsonNode approved = send(post("/api/v1/adoptions/{id}/approve", firstId)
                .header("Authorization", staffBearer), status().isOk());
        assertThat(approved.get("status").asText()).isEqualTo("APPROVED");

        // The competing application was auto-rejected when the first one was approved.
        send(post("/api/v1/adoptions/{id}/review", secondId)
                .header("Authorization", staffBearer), status().isConflict());

        // The pet is adopted, so a new application is refused with a ProblemDetail body.
        JsonNode problem = send(post("/api/v1/adoptions")
                .header("Authorization", thirdBearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson(petId)), status().isConflict());
        assertThat(problem.get("type").asText()).endsWith("/business-rule-violation");
        assertThat(problem.has("stackTrace")).isFalse();

        JsonNode certificate = send(get("/api/v1/adoptions/{id}/certificate", firstId)
                .header("Authorization", staffBearer), status().isOk());
        assertThat(certificate.get("petName").asText()).isEqualTo("Tester");
    }

    @Test
    void invalidApplicationReturnsValidationErrors() throws Exception {
        String firstBearer = registerAndLogin("wf-invalid-" + UUID.randomUUID() + "@example.com", "First Adopter");
        JsonNode problem = send(post("/api/v1/adoptions")
                .header("Authorization", firstBearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"), status().isBadRequest());

        assertThat(problem.get("errors").isArray()).isTrue();
        assertThat(problem.get("errors").size()).isPositive();
    }

    private String registerAndLogin(String email, String fullName) throws Exception {
        send(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s","fullName":"%s"}
                                """.formatted(email, TEST_PASSWORD, fullName)),
                status().isCreated());
        return loginBearer(email);
    }

    private String createBcryptStaffAndLogin(String email) throws Exception {
        appUserRepository.save(new AppUser(
                email, passwordEncoder.encode(TEST_PASSWORD), "Shelter Staff", null, Role.SHELTER_STAFF));
        return loginBearer(email);
    }

    private String loginBearer(String email) throws Exception {
        JsonNode tokens = send(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, TEST_PASSWORD)),
                status().isOk());
        return "Bearer " + tokens.get("accessToken").asText();
    }

    @Test
    void unknownPetReturnsNotFoundProblem() throws Exception {
        send(get("/api/v1/pets/{id}", 999_999L), status().isNotFound());
    }

    private String applicationJson(long petId) {
        return """
                {"petId":%d,"homeDescription":"Fenced garden and a family at home"}
                """.formatted(petId);
    }

    private JsonNode send(MockHttpServletRequestBuilder request, ResultMatcher expectedStatus) throws Exception {
        String body = mockMvc.perform(request)
                .andExpect(expectedStatus)
                .andReturn()
                .getResponse()
                .getContentAsString();
        return body.isBlank() ? objectMapper.createObjectNode() : objectMapper.readTree(body);
    }
}
