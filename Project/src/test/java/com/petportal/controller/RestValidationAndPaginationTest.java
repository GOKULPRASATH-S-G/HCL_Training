package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.model.AppUser;
import com.petportal.model.Owner;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.Role;
import com.petportal.model.Shelter;
import com.petportal.model.Vet;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.PetRepository;
import com.petportal.repository.ShelterRepository;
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

@SpringBootTest
@AutoConfigureMockMvc
class RestValidationAndPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void negativeAndZeroPathIdsReturn400WithErrorsArray() throws Exception {
        String adminBearer = bearerFor("phase4-admin-" + UUID.randomUUID() + "@petportal.local", Role.ADMIN);

        mockMvc.perform(get("/api/v1/pets/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("id"))
                .andExpect(jsonPath("$.errors[0].message").isNotEmpty());

        mockMvc.perform(get("/api/v1/adoptions/-1")
                        .header("Authorization", adminBearer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("id"));

        mockMvc.perform(delete("/api/v1/pets/0/vaccinations/0")
                        .header("Authorization", adminBearer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2));

        mockMvc.perform(put("/api/v1/appointments/-5")
                        .header("Authorization", adminBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledAt":"%s","reason":"Follow-up"}
                                """.formatted(Instant.now().plus(2, ChronoUnit.DAYS))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("id"));

        mockMvc.perform(get("/api/v1/users/0")
                        .header("Authorization", adminBearer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    void invalidDtoFieldsIncludingPositiveIdsAndLogoutReturn400() throws Exception {
        String staffBearer = bearerFor("phase4-staff-" + UUID.randomUUID() + "@petportal.local", Role.SHELTER_STAFF);
        String adopterBearer = bearerFor("phase4-adopter-" + UUID.randomUUID() + "@example.com", Role.ADOPTER);

        mockMvc.perform(post("/api/v1/pets")
                        .header("Authorization", staffBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Rex","species":"DOG","birthDate":"2023-01-01","shelterId":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("shelterId"));

        mockMvc.perform(post("/api/v1/adoptions")
                        .header("Authorization", adopterBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"petId":-2,"homeDescription":"Fenced yard"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("petId"));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", adopterBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("refreshToken"));
    }

    @Test
    void sortWhitelistAndPageResponseContractAreEnforcedWithout500() throws Exception {
        String staffBearer = bearerFor("phase4-sort-staff-" + UUID.randomUUID() + "@petportal.local", Role.SHELTER_STAFF);
        String adminBearer = bearerFor("phase4-sort-admin-" + UUID.randomUUID() + "@petportal.local", Role.ADMIN);

        Shelter shelter = shelterRepository.save(new Shelter("Sort Shelter", "Pune"));
        Pet pet = petRepository.save(new Pet("Alpha", PetSpecies.DOG, "Indie",
                LocalDate.of(2023, 1, 10), null, Set.of("calm"), shelter));

        // Stable PageResponse envelope and whitelisted sorts on pets
        mockMvc.perform(get("/api/v1/pets")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.pageable").doesNotExist())
                .andExpect(jsonPath("$.number").doesNotExist());

        mockMvc.perform(get("/api/v1/pets").param("sort", "species,asc"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/pets").param("sort", "birthDate,desc"))
                .andExpect(status().isOk());

        // Unsupported pet sort -> 400 ProblemDetail listing allowed properties
        String badPetSort = mockMvc.perform(get("/api/v1/pets").param("sort", "unknownProp"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("name, species, birthDate")))
                .andReturn().getResponse().getContentAsString();
        assertThat(badPetSort).doesNotContain("Exception").doesNotContain("SELECT ");

        // Adoptions sort whitelist
        mockMvc.perform(get("/api/v1/adoptions")
                        .header("Authorization", staffBearer)
                        .param("sort", "status,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));

        mockMvc.perform(get("/api/v1/adoptions")
                        .header("Authorization", staffBearer)
                        .param("sort", "petName"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("createdAt, status")));

        // Visits & Users sort whitelists reject unknown fields with 400
        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId())
                        .header("Authorization", adminBearer)
                        .param("sort", "badField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("visitedAt")));

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", adminBearer)
                        .param("sort", "passwordHash"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("email")));
    }

    @Test
    void everyCreateEndpointReturns201WithLocationHeaderAndErrorsNeverLeakSqlOrStackTrace() throws Exception {
        String staffBearer = bearerFor("phase4-c-staff-" + UUID.randomUUID() + "@petportal.local", Role.SHELTER_STAFF);
        String vetBearer = bearerFor("phase4-c-vet-" + UUID.randomUUID() + "@petportal.local", Role.VETERINARIAN);

        String adopterEmail = "phase4-c-adopter-" + UUID.randomUUID() + "@example.com";
        AppUser adopter = appUserRepository.save(new AppUser(adopterEmail, "Adopter One", Role.ADOPTER, null, null));
        Owner owner = ownerRepository.save(new Owner("Adopter One", adopterEmail, "+91 90000 00000", adopter));
        String adopterBearer = "Bearer " + jwtService.generateAccessToken(adopter);

        Shelter shelter = shelterRepository.save(new Shelter("Create Shelter", "Kochi"));
        Vet vet = vetRepository.save(new Vet("Dr. Location", "LIC-" + UUID.randomUUID()));

        Pet ownedPet = new Pet("OwnedPup", PetSpecies.DOG, "Beagle",
                LocalDate.of(2022, 1, 1), null, Set.of("gentle"), shelter);
        ownedPet.markAdopted(owner);
        ownedPet = petRepository.save(ownedPet);

        // Pets create -> 201 + Location
        mockMvc.perform(post("/api/v1/pets")
                        .header("Authorization", staffBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Nova","species":"CAT","birthDate":"2024-02-01","shelterId":%d}
                                """.formatted(shelter.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/v1/pets/")));

        // Appointment create -> 201 + Location
        mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", adopterBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "vetId": %d,
                                  "scheduledAt": "%s",
                                  "reason": "Annual exam"
                                }
                                """.formatted(ownedPet.getId(), vet.getId(),
                                Instant.now().plus(3, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/v1/appointments/")));

        // Visit create -> 201 + Location
        mockMvc.perform(post("/api/v1/pets/{petId}/visits", ownedPet.getId())
                        .header("Authorization", vetBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vetId": %d, "notes": "Vitals normal"}
                                """.formatted(vet.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        org.hamcrest.Matchers.startsWith("/api/v1/pets/" + ownedPet.getId() + "/visits/")));

        // Vaccination create -> 201 + Location
        mockMvc.perform(post("/api/v1/pets/{petId}/vaccinations", ownedPet.getId())
                        .header("Authorization", vetBearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vetId": %d,
                                  "vaccineName": "Rabies",
                                  "administeredOn": "2026-01-01",
                                  "nextDueOn": "2027-01-01"
                                }
                                """.formatted(vet.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        org.hamcrest.Matchers.startsWith("/api/v1/pets/" + ownedPet.getId() + "/vaccinations/")));

        // Not-found 404 ProblemDetail never leaks SQL or stack trace
        String notFoundBody = mockMvc.perform(get("/api/v1/pets/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andReturn().getResponse().getContentAsString();
        assertThat(notFoundBody).doesNotContain("stackTrace").doesNotContain("SELECT ").doesNotContain("CONSTRAINT");
    }

    private String bearerFor(String email, Role role) {
        AppUser user = appUserRepository.save(new AppUser(email, role.name(), role, null, null));
        return "Bearer " + jwtService.generateAccessToken(user);
    }
}
