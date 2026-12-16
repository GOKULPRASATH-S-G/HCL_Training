package com.petportal.adoption;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petportal.shelter.Shelter;
import com.petportal.shelter.ShelterRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** End-to-end API test of FR1-FR4 plus the one-approved-adoption rule (NFR-P1). */
@SpringBootTest
@AutoConfigureMockMvc
class AdoptionWorkflowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShelterRepository shelterRepository;

    @Test
    void approvalBlocksFurtherAdoptionsAndRejectsOpenApplications() throws Exception {
        long shelterId = shelterRepository.save(new Shelter("Test Shelter", "Chennai")).getId();
        long petId = send(post("/api/v1/pets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Tester","species":"DOG","birthDate":"2023-01-01","shelterId":%d}
                        """.formatted(shelterId)), status().isCreated()).get("id").asLong();

        long firstId = send(post("/api/v1/adoptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson(petId, "first@example.com")), status().isCreated()).get("id").asLong();
        long secondId = send(post("/api/v1/adoptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson(petId, "second@example.com")), status().isCreated()).get("id").asLong();

        send(post("/api/v1/adoptions/{id}/review", firstId), status().isOk());
        String visitTime = Instant.now().plus(3, ChronoUnit.DAYS).toString();
        send(post("/api/v1/adoptions/{id}/home-visits", firstId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"scheduledAt\":\"" + visitTime + "\"}"), status().isOk());

        JsonNode approved = send(post("/api/v1/adoptions/{id}/approve", firstId), status().isOk());
        assertThat(approved.get("status").asText()).isEqualTo("APPROVED");

        // The competing application was auto-rejected when the first one was approved.
        send(post("/api/v1/adoptions/{id}/review", secondId), status().isConflict());

        // The pet is adopted, so a new application is refused with a ProblemDetail body.
        JsonNode problem = send(post("/api/v1/adoptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson(petId, "third@example.com")), status().isConflict());
        assertThat(problem.get("type").asText()).endsWith("/business-rule-violation");
        assertThat(problem.has("stackTrace")).isFalse();

        JsonNode certificate = send(get("/api/v1/adoptions/{id}/certificate", firstId), status().isOk());
        assertThat(certificate.get("petName").asText()).isEqualTo("Tester");
    }

    @Test
    void invalidApplicationReturnsValidationErrors() throws Exception {
        JsonNode problem = send(post("/api/v1/adoptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"), status().isBadRequest());

        assertThat(problem.get("errors").isArray()).isTrue();
        assertThat(problem.get("errors").size()).isPositive();
    }

    @Test
    void unknownPetReturnsNotFoundProblem() throws Exception {
        send(get("/api/v1/pets/{id}", 999_999L), status().isNotFound());
    }

    private String applicationJson(long petId, String email) {
        return """
                {"petId":%d,"applicantName":"Test Adopter","applicantEmail":"%s",
                 "applicantPhone":"+91 98765 43210","homeDescription":"Fenced garden and a family at home"}
                """.formatted(petId, email);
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
