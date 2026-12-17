package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import com.petportal.model.Vaccination;
import com.petportal.repository.VaccinationRepository;

@SpringBootTest
@AutoConfigureMockMvc
class VaccinationUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private VaccinationRepository vaccinationRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void putCorrectsVaccinationAndResetsReminderWhenNextDueOnChanges() throws Exception {
        ensureAdminUser();
        long petId = createPet("Simba");
        long vetId = vetRepository.save(new Vet("Dr. Priya", "LIC-" + UUID.randomUUID())).getId();

        long vaccId = send(post("/api/v1/pets/{petId}/vaccinations", petId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vetId": %d,
                                  "vaccineName": "DHPP",
                                  "administeredOn": "2026-06-01",
                                  "nextDueOn": "2027-06-01"
                                }
                                """.formatted(vetId)),
                status().isCreated()).get("id").asLong();

        Vaccination entity = vaccinationRepository.findById(vaccId).orElseThrow();
        entity.markReminderSent(Instant.parse("2027-05-26T08:00:00Z"));
        vaccinationRepository.save(entity);

        JsonNode unchangedDue = send(put("/api/v1/pets/{petId}/vaccinations/{id}", petId, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vaccineName": "DHPP Booster",
                                  "administeredOn": "2026-06-01",
                                  "nextDueOn": "2027-06-01"
                                }
                                """),
                status().isOk());
        assertThat(unchangedDue.get("vaccineName").asText()).isEqualTo("DHPP Booster");
        assertThat(unchangedDue.get("reminderSentAt").isNull()).isFalse();

        JsonNode changedDue = send(put("/api/v1/pets/{petId}/vaccinations/{id}", petId, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vaccineName": "DHPP Booster",
                                  "administeredOn": "2026-06-01",
                                  "nextDueOn": "2027-07-01"
                                }
                                """),
                status().isOk());
        assertThat(changedDue.get("nextDueOn").asText()).isEqualTo("2027-07-01");
        assertThat(changedDue.get("reminderSentAt").isNull()).isTrue();
    }

    @Test
    void putValidatesDatesAndOwnershipAndDeleteRemovesRecord() throws Exception {
        ensureAdminUser();
        long petA = createPet("PetA");
        long petB = createPet("PetB");
        long vetId = vetRepository.save(new Vet("Dr. Arjun", "LIC-" + UUID.randomUUID())).getId();

        long vaccId = send(post("/api/v1/pets/{petId}/vaccinations", petA)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vetId": %d,
                                  "vaccineName": "Rabies",
                                  "administeredOn": "2026-05-01",
                                  "nextDueOn": "2027-05-01"
                                }
                                """.formatted(vetId)),
                status().isCreated()).get("id").asLong();

        mockMvc.perform(put("/api/v1/pets/{petId}/vaccinations/{id}", petA, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vaccineName": "Rabies",
                                  "administeredOn": "2026-05-10",
                                  "nextDueOn": "2026-05-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());

        mockMvc.perform(put("/api/v1/pets/{petId}/vaccinations/{id}", petB, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vaccineName": "Rabies",
                                  "administeredOn": "2026-05-01",
                                  "nextDueOn": "2027-05-01"
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/pets/{petId}/vaccinations/{id}", petB, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/pets/{petId}/vaccinations/{id}", petA, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/pets/{petId}/vaccinations/{id}", petA, vaccId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local"))
                .andExpect(status().isNotFound());
    }

    private void ensureAdminUser() {
        if (appUserRepository.findByEmailIgnoreCase("admin@petportal.local").isEmpty()) {
            appUserRepository.save(new AppUser("admin@petportal.local", "Portal Admin", Role.ADMIN, null, null));
        }
    }

    private long createPet(String name) throws Exception {
        long shelterId = shelterRepository.save(new Shelter("Vacc Shelter", "Bengaluru")).getId();
        return send(post("/api/v1/pets")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "admin@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "species": "CAT",
                                  "birthDate": "2024-01-15",
                                  "shelterId": %d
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
