package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.AppUser;
import com.petportal.repository.AppUserRepository;
import com.petportal.common.web.DemoUserInterceptor;
import com.petportal.model.Role;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CertificateResponseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void certificateEndpointReturnsExpectedJsonKeys() throws Exception {
        if (appUserRepository.findByEmailIgnoreCase("staff@petportal.local").isEmpty()) {
            appUserRepository.save(new AppUser("staff@petportal.local", "Shelter Staff", Role.SHELTER_STAFF, null, null));
        }
        if (appUserRepository.findByEmailIgnoreCase("cert-meera@example.com").isEmpty()) {
            appUserRepository.save(new AppUser("cert-meera@example.com", "Meera Nair", Role.ADOPTER, null, null));
        }

        long shelterId = shelterRepository.save(new Shelter("Cert Shelter", "Kochi")).getId();
        String petResponse = mockMvc.perform(post("/api/v1/pets")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "staff@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Luna","species":"CAT","birthDate":"2023-06-01","shelterId":%d}
                                """.formatted(shelterId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long petId = objectMapper.readTree(petResponse).get("id").asLong();

        String appResponse = mockMvc.perform(post("/api/v1/adoptions")
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "cert-meera@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"petId":%d,"applicantName":"Meera Nair","applicantEmail":"cert-meera@example.com",
                                 "homeDescription":"Sunlit apartment with balcony netting"}
                                """.formatted(petId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long appId = objectMapper.readTree(appResponse).get("id").asLong();

        mockMvc.perform(post("/api/v1/adoptions/{id}/review", appId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "staff@petportal.local"))
                .andExpect(status().isOk());
        String visitTime = Instant.now().plus(2, ChronoUnit.DAYS).toString();
        mockMvc.perform(post("/api/v1/adoptions/{id}/home-visits", appId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "staff@petportal.local")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduledAt\":\"" + visitTime + "\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/adoptions/{id}/approve", appId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "staff@petportal.local"))
                .andExpect(status().isOk());

        String certJson = mockMvc.perform(get("/api/v1/adoptions/{id}/certificate", appId)
                        .header(DemoUserInterceptor.DEMO_USER_HEADER, "staff@petportal.local"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode cert = objectMapper.readTree(certJson);

        Set<String> keys = new TreeSet<>();
        cert.fieldNames().forEachRemaining(keys::add);
        assertThat(keys).containsExactlyInAnyOrder(
                "certificateNumber", "petName", "species", "adopterName", "shelterName", "issuedAt");
        assertThat(cert.get("certificateNumber").asText()).isEqualTo("PAC-" + appId);
        assertThat(cert.get("petName").asText()).isEqualTo("Luna");
        assertThat(cert.get("species").asText()).isEqualTo("CAT");
        assertThat(cert.get("adopterName").asText()).isEqualTo("Meera Nair");
        assertThat(cert.get("shelterName").asText()).isEqualTo("Cert Shelter");
        assertThat(cert.get("issuedAt").asText()).isNotBlank();
    }
}
