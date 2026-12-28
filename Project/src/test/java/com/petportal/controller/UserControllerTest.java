package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.nio.charset.StandardCharsets;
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
import com.petportal.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    private static final String ADMIN_EMAIL = "user-crud-admin@petportal.local";
    private static final String STAFF_EMAIL = "user-crud-staff@petportal.local";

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
    private JwtService jwtService;

    private Shelter shelter;
    private Vet vet;

    @BeforeEach
    void setUp() {
        shelter = shelterRepository.save(new Shelter("User Test Shelter", "Pune"));
        vet = vetRepository.save(new Vet("Dr. User Test", "LIC-" + UUID.randomUUID().toString().substring(0, 12)));
        ensureUser(ADMIN_EMAIL, "User Admin", Role.ADMIN, null, null);
        ensureUser(STAFF_EMAIL, "User Staff", Role.SHELTER_STAFF, null, shelter);
    }

    @Test
    void crudLifecycleAndRoleFilterWorkForAdmin() throws Exception {
        String email = "kiran." + UUID.randomUUID().toString().substring(0, 8) + "@petportal.local";

        String createdJson = mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "fullName": "Kiran Patel",
                                  "role": "SHELTER_STAFF",
                                  "shelterId": %d
                                }
                                """.formatted(email.toUpperCase(), shelter.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/v1/users/")))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value("Kiran Patel"))
                .andExpect(jsonPath("$.role").value("SHELTER_STAFF"))
                .andExpect(jsonPath("$.shelterId").value(shelter.getId()))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        long userId = objectMapper.readTree(createdJson).get("id").asLong();

        mockMvc.perform(get("/api/v1/users/{id}", userId)
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value(email));

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .param("role", "SHELTER_STAFF")
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].email", hasItem(email)))
                .andExpect(jsonPath("$.content[*].role", not(hasItem("ADMIN"))));

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "fullName": "Dr. Kiran Patel",
                                  "role": "VETERINARIAN",
                                  "vetId": %d
                                }
                                """.formatted(email, vet.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Dr. Kiran Patel"))
                .andExpect(jsonPath("$.role").value("VETERINARIAN"))
                .andExpect(jsonPath("$.vetId").value(vet.getId()))
                .andExpect(jsonPath("$.shelterId").doesNotExist());

        mockMvc.perform(patch("/api/v1/users/{id}", userId)
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Dr. Kiran R. Patel"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Dr. Kiran R. Patel"))
                .andExpect(jsonPath("$.role").value("VETERINARIAN"))
                .andExpect(jsonPath("$.vetId").value(vet.getId()));

        mockMvc.perform(delete("/api/v1/users/{id}", userId)
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/{id}", userId)
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationDuplicateAndRoleChecksReturnExpectedErrors() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", bearer(STAFF_EMAIL)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "fullName": "Duplicate Email",
                                  "role": "ADOPTER"
                                }
                                """.formatted(STAFF_EMAIL)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "not-an-email",
                                  "fullName": "",
                                  "role": "ADOPTER"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void openApiExposesUsersTagAndBearerSecurityScheme() throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode root = objectMapper.readTree(json);
        JsonNode listUsers = root.at("/paths/~1api~1v1~1users/get");
        assertThat(listUsers.path("tags").toString()).contains("Users");
        assertThat(root.at("/components/securitySchemes/bearerAuth/scheme").asText()).isEqualTo("bearer");
    }

    private String bearer(String email) {
        AppUser user = appUserRepository.findByEmailIgnoreCase(email).orElseThrow();
        return "Bearer " + jwtService.generateAccessToken(user);
    }

    private void ensureUser(String email, String fullName, Role role, Vet vetRef, Shelter shelterRef) {
        if (appUserRepository.findByEmailIgnoreCase(email).isEmpty()) {
            appUserRepository.save(new AppUser(email, fullName, role, vetRef, shelterRef));
        }
    }
}
