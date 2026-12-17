package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.AppUser;
import com.petportal.repository.AppUserRepository;
import com.petportal.common.web.DemoUserInterceptor;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class PetUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void putReplacesEditableFieldsAndNormalizesTraitsWithoutChangingStatus() throws Exception {
        ensureUser("admin@petportal.local", "Portal Admin", Role.ADMIN);
        long petId = createPet("Bruno");

        JsonNode updated = send(put("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  Bruno Updated  ",
                                  "breed": "Golden Retriever",
                                  "birthDate": "2022-05-10",
                                  "traits": ["  Calm ", "CALM", "", "playful"],
                                  "photoUrl": "https://example.org/pets/bruno-new.jpg"
                                }
                                """),
                status().isOk());

        assertThat(updated.get("name").asText()).isEqualTo("Bruno Updated");
        assertThat(updated.get("breed").asText()).isEqualTo("Golden Retriever");
        assertThat(updated.get("birthDate").asText()).isEqualTo("2022-05-10");
        assertThat(updated.get("status").asText()).isEqualTo("AVAILABLE");
        assertThat(updated.get("photoUrl").asText()).isEqualTo("https://example.org/pets/bruno-new.jpg");
        assertThat(updated.get("traits")).hasSize(2);
        assertThat(updated.get("traits").get(0).asText()).isEqualTo("calm");
        assertThat(updated.get("traits").get(1).asText()).isEqualTo("playful");
    }

    @Test
    void patchUpdatesOnlySuppliedFieldsAndLeavesOthersUnchanged() throws Exception {
        ensureUser("admin@petportal.local", "Portal Admin", Role.ADMIN);
        long petId = createPet("Luna");

        JsonNode patched = send(patch("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"breed": "Poodle mix"}
                                """),
                status().isOk());

        assertThat(patched.get("name").asText()).isEqualTo("Luna");
        assertThat(patched.get("breed").asText()).isEqualTo("Poodle mix");
        assertThat(patched.get("birthDate").asText()).isEqualTo("2023-03-01");
        assertThat(patched.get("photoUrl").asText()).isEqualTo("https://example.org/pets/original.jpg");
        assertThat(patched.get("traits").get(0).asText()).isEqualTo("friendly");
        assertThat(patched.get("status").asText()).isEqualTo("AVAILABLE");
    }

    @Test
    void putAndPatchReturn400ForInvalidBodiesAnd404ForUnknownId() throws Exception {
        ensureUser("admin@petportal.local", "Portal Admin", Role.ADMIN);
        long petId = createPet("Milo");

        mockMvc.perform(put("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"  ","birthDate":"2023-03-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());

        mockMvc.perform(patch("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"   ","birthDate":"2999-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());

        mockMvc.perform(put("/api/v1/pets/{id}", 999_999L)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ghost","birthDate":"2023-03-01"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/pets/{id}", 999_999L)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ghost"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/pets/{id}", 999_999L)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isNotFound());
    }

    @Test
    void newPetWithNoHistoryCanBeDeletedAndThenReturns404() throws Exception {
        ensureUser("admin@petportal.local", "Portal Admin", Role.ADMIN);
        long petId = createPet("Biscuit");

        mockMvc.perform(delete("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/pets/{id}", petId))
                .andExpect(status().isNotFound());
    }

    @Test
    void adoptedPetCannotBeDeleted() throws Exception {
        ensureUser("admin@petportal.local", "Portal Admin", Role.ADMIN);
        String email = UUID.randomUUID() + "@example.com";
        ensureUser(email, "Asha", Role.ADOPTER);
        long petId = createPet("Coco");

        long appId = send(post("/api/v1/adoptions")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, email)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "applicantName": "Asha",
                                  "applicantEmail": "%s",
                                  "applicantPhone": "+91 98765 00001",
                                  "homeDescription": "Large yard and prior pet experience"
                                }
                                """.formatted(petId, email)),
                status().isCreated()).get("id").asLong();

        send(post("/api/v1/adoptions/{id}/review", appId)
                .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"), status().isOk());
        String visitTime = Instant.now().plus(2, ChronoUnit.DAYS).toString();
        send(post("/api/v1/adoptions/{id}/home-visits", appId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduledAt\":\"" + visitTime + "\"}"),
                status().isOk());
        send(post("/api/v1/adoptions/{id}/approve", appId)
                .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"), status().isOk());

        mockMvc.perform(delete("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Pet " + petId + " has adoption history and cannot be deleted."));
    }

    @Test
    void petWithVaccinationHistoryCannotBeDeleted() throws Exception {
        ensureUser("admin@petportal.local", "Portal Admin", Role.ADMIN);
        long petId = createPet("Rocky");
        long vetId = vetRepository.save(new Vet("Dr. Meera", "LIC-" + UUID.randomUUID())).getId();

        send(post("/api/v1/pets/{petId}/vaccinations", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vetId": %d,
                                  "vaccineName": "Rabies",
                                  "administeredOn": "2026-01-10",
                                  "nextDueOn": "2027-01-10"
                                }
                                """.formatted(vetId)),
                status().isCreated());

        mockMvc.perform(delete("/api/v1/pets/{id}", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isConflict());
    }

    private void ensureUser(String email, String fullName, Role role) {
        if (appUserRepository.findByEmailIgnoreCase(email).isEmpty()) {
            appUserRepository.save(new AppUser(email, fullName, role, null, null));
        }
    }

    private long createPet(String name) throws Exception {
        long shelterId = shelterRepository.save(new Shelter("Test Shelter", "Chennai")).getId();
        return send(post("/api/v1/pets")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "species": "DOG",
                                  "breed": "Labrador mix",
                                  "birthDate": "2023-03-01",
                                  "shelterId": %d,
                                  "traits": ["friendly"],
                                  "photoUrl": "https://example.org/pets/original.jpg"
                                }
                                """.formatted(name, shelterId)),
                status().isCreated()).get("id").asLong();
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
