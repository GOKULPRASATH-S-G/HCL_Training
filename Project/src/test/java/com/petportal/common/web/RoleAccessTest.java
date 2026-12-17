package com.petportal.common.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.repository.AppUserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class RoleAccessTest {

    private static final String ADMIN_EMAIL = "role-admin@petportal.local";
    private static final String STAFF_EMAIL = "role-staff@petportal.local";
    private static final String VET_EMAIL = "role-vet@petportal.local";
    private static final String ASHA_EMAIL = "role-asha@example.com";
    private static final String OTHER_ADOPTER_EMAIL = "role-other@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private PetRepository petRepository;

    private Shelter shelter;
    private Vet vet;

    @BeforeEach
    void setUpUsersAndFixtures() {
        shelter = shelterRepository.save(new Shelter("Role Test Shelter", "Bengaluru"));
        vet = vetRepository.save(new Vet("Dr. Role Vet", "LIC-" + UUID.randomUUID().toString().substring(0, 12)));

        ensureUser(ADMIN_EMAIL, "Portal Admin", Role.ADMIN, null, null);
        ensureUser(STAFF_EMAIL, "Shelter Staff", Role.SHELTER_STAFF, null, shelter);
        ensureUser(VET_EMAIL, "Dr. Role Vet", Role.VETERINARIAN, vet, null);
        ensureUser(ASHA_EMAIL, "Asha Raman", Role.ADOPTER, null, null);
        ensureUser(OTHER_ADOPTER_EMAIL, "Other Adopter", Role.ADOPTER, null, null);
    }

    @Test
    void missingOrUnknownHeaderOnProtectedEndpointReturns401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/reports/adoptions/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Send the X-Demo-User header with a known user email."));

        mockMvc.perform(get("/api/v1/adoptions")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "nobody@petportal.local"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Send the X-Demo-User header with a known user email."));
    }

    @Test
    void publicPetEndpointsWorkWithoutHeader() throws Exception {
        Pet pet = petRepository.save(new Pet("PublicDog", PetSpecies.DOG, "Indie",
                LocalDate.of(2023, 4, 1), null, Set.of("friendly"), shelter));

        mockMvc.perform(get("/api/v1/pets"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/pets/{id}", pet.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("PublicDog"));
    }

    @Test
    void wrongRoleIsRejectedWith403ProblemDetail() throws Exception {
        Pet pet = petRepository.save(new Pet("WorkflowDog", PetSpecies.DOG, "Beagle",
                LocalDate.of(2023, 2, 1), null, Set.of("calm"), shelter));

        String appBody = mockMvc.perform(post("/api/v1/adoptions")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "applicantName": "Asha Raman",
                                  "applicantEmail": "%s",
                                  "applicantPhone": "+91 98765 43210",
                                  "homeDescription": "Fenced yard and family at home"
                                }
                                """.formatted(pet.getId(), ASHA_EMAIL)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long appId = objectMapper.readTree(appBody).get("id").asLong();

        mockMvc.perform(post("/api/v1/adoptions/{id}/approve", appId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value("Your role cannot perform this action."));

        mockMvc.perform(get("/api/v1/reports/adoptions/summary")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, STAFF_EMAIL))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value("Your role cannot perform this action."));

        mockMvc.perform(get("/api/v1/reports/adoptions/summary")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ADMIN_EMAIL))
                .andExpect(status().isOk());
    }

    @Test
    void adopterOwnershipRulesAreEnforcedForApplicationsAppointmentsAndVisits() throws Exception {
        Owner ashaOwner = ownerRepository.findByEmailIgnoreCase(ASHA_EMAIL)
                .orElseGet(() -> ownerRepository.save(new Owner("Asha Raman", ASHA_EMAIL, "+91 98765 43210")));
        Owner otherOwner = ownerRepository.findByEmailIgnoreCase(OTHER_ADOPTER_EMAIL)
                .orElseGet(() -> ownerRepository.save(new Owner("Other Adopter", OTHER_ADOPTER_EMAIL, "+91 90000 12345")));

        Pet availablePet = petRepository.save(new Pet("OpenCat", PetSpecies.CAT, "DSH",
                LocalDate.of(2024, 1, 10), null, Set.of("curious"), shelter));

        Pet ashaPet = new Pet("AshaDog", PetSpecies.DOG, "Labrador",
                LocalDate.of(2022, 5, 1), null, Set.of("friendly"), shelter);
        ashaPet.markAdopted(ashaOwner);
        ashaPet = petRepository.save(ashaPet);

        Pet otherPet = new Pet("OtherDog", PetSpecies.DOG, "Pug",
                LocalDate.of(2022, 6, 1), null, Set.of("quiet"), shelter);
        otherPet.markAdopted(otherOwner);
        otherPet = petRepository.save(otherPet);

        // ADOPTER submits an application with someone else's email -> 403
        mockMvc.perform(post("/api/v1/adoptions")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "applicantName": "Someone Else",
                                  "applicantEmail": "%s",
                                  "applicantPhone": "+91 98765 43210",
                                  "homeDescription": "Apartment near park"
                                }
                                """.formatted(availablePet.getId(), OTHER_ADOPTER_EMAIL)))
                .andExpect(status().isForbidden());

        Instant slot1 = Instant.now().plus(10, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        Instant slot2 = Instant.now().plus(11, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);

        // ADOPTER books for another owner's pet -> 403
        mockMvc.perform(post("/api/v1/appointments")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "ownerId": %d,
                                  "vetId": %d,
                                  "scheduledAt": "%s",
                                  "reason": "Checkup"
                                }
                                """.formatted(otherPet.getId(), otherOwner.getId(), vet.getId(), slot1)))
                .andExpect(status().isForbidden());

        // ADOPTER books for their own pet -> 201
        mockMvc.perform(post("/api/v1/appointments")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": %d,
                                  "ownerId": %d,
                                  "vetId": %d,
                                  "scheduledAt": "%s",
                                  "reason": "Wellness visit"
                                }
                                """.formatted(ashaPet.getId(), ashaOwner.getId(), vet.getId(), slot2)))
                .andExpect(status().isCreated());

        // VETERINARIAN records a visit -> 201
        mockMvc.perform(post("/api/v1/pets/{petId}/visits", ashaPet.getId())
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, VET_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vetId": %d, "notes": "Healthy checkup"}
                                """.formatted(vet.getId())))
                .andExpect(status().isCreated());

        // ADOPTER views visits for their own pet -> 200; for another owner's pet -> 403
        mockMvc.perform(get("/api/v1/pets/{petId}/visits", ashaPet.getId())
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].notes").value("Healthy checkup"));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits", otherPet.getId())
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, ASHA_EMAIL))
                .andExpect(status().isForbidden());
    }

    @Test
    void openApiAddsDemoUserHeaderOnlyToProtectedOperations() throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode paths = objectMapper.readTree(json).get("paths");

        JsonNode publicPetsGet = paths.get("/api/v1/pets").get("get");
        assertThat(hasHeader(publicPetsGet, DemoUserInterceptor.DEMO_USER_HEADER)).isFalse();

        JsonNode publicPetByIdGet = paths.get("/api/v1/pets/{id}").get("get");
        assertThat(hasHeader(publicPetByIdGet, DemoUserInterceptor.DEMO_USER_HEADER)).isFalse();

        JsonNode protectedPetsPost = paths.get("/api/v1/pets").get("post");
        assertThat(hasHeader(protectedPetsPost, DemoUserInterceptor.DEMO_USER_HEADER)).isTrue();

        JsonNode protectedSummaryGet = paths.get("/api/v1/reports/adoptions/summary").get("get");
        assertThat(hasHeader(protectedSummaryGet, DemoUserInterceptor.DEMO_USER_HEADER)).isTrue();
    }

    private boolean hasHeader(JsonNode operation, String headerName) {
        JsonNode params = operation.get("parameters");
        if (params == null || !params.isArray()) {
            return false;
        }
        for (JsonNode param : params) {
            if ("header".equals(param.path("in").asText())
                    && headerName.equalsIgnoreCase(param.path("name").asText())) {
                return true;
            }
        }
        return false;
    }

    private void ensureUser(String email, String fullName, Role role, Vet assignedVet, Shelter assignedShelter) {
        if (appUserRepository.findByEmailIgnoreCase(email).isEmpty()) {
            appUserRepository.save(new AppUser(email, fullName, role, assignedVet, assignedShelter));
        }
    }
}
