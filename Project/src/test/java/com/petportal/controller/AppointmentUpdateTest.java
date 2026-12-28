package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.model.Owner;
import com.petportal.repository.OwnerRepository;
import com.petportal.model.Pet;
import com.petportal.repository.PetRepository;
import com.petportal.model.PetSpecies;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.VetRepository;
import com.petportal.security.JwtService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;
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
class AppointmentUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void rescheduleAllowsKeepingOwnSlotRejectsDoubleBookingAndCancelDeletes() throws Exception {
        AppUser admin = appUserRepository.findByEmailIgnoreCase("admin@petportal.local")
                .orElseGet(() -> appUserRepository.save(
                        new AppUser("admin@petportal.local", "Portal Admin", Role.ADMIN, null, null)));
        String adminBearer = "Bearer " + jwtService.generateAccessToken(admin);

        String adopterEmail = "appt-" + UUID.randomUUID() + "@example.com";
        AppUser adopter = appUserRepository.save(
                new AppUser(adopterEmail, "Karthik", Role.ADOPTER, null, null));
        String adopterBearer = "Bearer " + jwtService.generateAccessToken(adopter);

        Shelter shelter = shelterRepository.save(new Shelter("Clinic Shelter", "Hyderabad"));
        Owner owner = ownerRepository.save(new Owner("Karthik", adopterEmail, "+91 90000 11111", adopter));
        Pet petA = createOwnedPet("Max", shelter, owner);
        Pet petB = createOwnedPet("Bella", shelter, owner);
        Vet vet = vetRepository.save(new Vet("Dr. Nair", "LIC-" + UUID.randomUUID()));

        Instant slotOne = Instant.now().plus(5, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        Instant slotTwo = Instant.now().plus(6, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        Instant slotThree = Instant.now().plus(7, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);

        long apptA = bookAppointment(adopterBearer, petA.getId(), vet.getId(), slotOne, "Initial checkup");
        bookAppointment(adopterBearer, petB.getId(), vet.getId(), slotTwo, "Dental checkup");

        JsonNode sameSlot = send(put("/api/v1/appointments/{id}", apptA)
                        .header("Authorization", adminBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt":"%s","reason":"Updated checkup notes"}
                                """.formatted(slotOne)),
                status().isOk());
        assertThat(sameSlot.get("scheduledAt").asText()).isEqualTo(slotOne.toString());
        assertThat(sameSlot.get("reason").asText()).isEqualTo("Updated checkup notes");

        mockMvc.perform(put("/api/v1/appointments/{id}", apptA)
                        .header("Authorization", adminBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt":"%s","reason":"Conflicting slot"}
                                """.formatted(slotTwo)))
                .andExpect(status().isConflict());

        JsonNode moved = send(put("/api/v1/appointments/{id}", apptA)
                        .header("Authorization", adminBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt":"%s","reason":"Rescheduled wellness visit"}
                                """.formatted(slotThree)),
                status().isOk());
        assertThat(moved.get("scheduledAt").asText()).isEqualTo(slotThree.toString());

        Instant past = Instant.now().minus(1, ChronoUnit.DAYS);
        mockMvc.perform(put("/api/v1/appointments/{id}", apptA)
                        .header("Authorization", adminBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt":"%s","reason":""}
                                """.formatted(past)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());

        mockMvc.perform(delete("/api/v1/appointments/{id}", apptA)
                        .header("Authorization", adminBearer))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/appointments/{id}", apptA)
                        .header("Authorization", adminBearer))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/appointments/{id}", 999_999L)
                        .header("Authorization", adminBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt":"%s","reason":"Missing"}
                                """.formatted(slotThree)))
                .andExpect(status().isNotFound());
    }

    private Pet createOwnedPet(String name, Shelter shelter, Owner owner) {
        Pet pet = new Pet(name, PetSpecies.DOG, "Beagle", LocalDate.of(2022, 4, 1),
                null, Set.of("calm"), shelter);
        pet.markAdopted(owner);
        return petRepository.save(pet);
    }

    private long bookAppointment(String bearerToken, long petId, long vetId, Instant scheduledAt, String reason)
            throws Exception {
        return send(post("/api/v1/appointments")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "vetId": %d,
                                  "scheduledAt": "%s",
                                  "reason": "%s"
                                }
                                """.formatted(petId, vetId, scheduledAt, reason)),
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
