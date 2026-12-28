package com.petportal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiSpecTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void openApiVersionIs30AndSpecExportsToDocs() throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode root = objectMapper.readTree(json);
        String openApiVersion = root.get("openapi").asText();
        System.out.println("Detected OpenAPI version: " + openApiVersion);
        assertThat(openApiVersion).startsWith("3.0.");

        assertThat(root.at("/info/title").asText()).isEqualTo("Pet Adoption & Veterinary Clinic Portal API");
        assertThat(root.at("/info/version").asText()).isEqualTo("1.0");
        assertThat(root.at("/info/description").asText()).isNotBlank();
        assertThat(root.at("/info/contact/email").asText()).isNotBlank();
        assertThat(root.at("/components/securitySchemes/bearerAuth/scheme").asText()).isEqualTo("bearer");
        assertThat(root.at("/security/0/bearerAuth").isArray()).isTrue();

        JsonNode paths = root.get("paths");
        assertThat(paths.at("/~1api~1v1~1auth~1register/post/security").isEmpty()).isTrue();
        assertThat(paths.at("/~1api~1v1~1auth~1login/post/security").isEmpty()).isTrue();
        assertThat(paths.at("/~1api~1v1~1auth~1refresh/post/security").isEmpty()).isTrue();
        assertThat(paths.at("/~1api~1v1~1pets/get/security").isEmpty()).isTrue();
        assertThat(paths.at("/~1api~1v1~1pets~1{id}/get/security").isEmpty()).isTrue();

        assertThat(paths.at("/~1api~1v1~1auth~1register/post/requestBody/content/application~1json/examples").size())
                .isPositive();
        assertThat(paths.at("/~1api~1v1~1auth~1login/post/requestBody/content/application~1json/examples").size())
                .isPositive();
        assertThat(paths.at("/~1api~1v1~1adoptions/post/requestBody/content/application~1json/examples").size())
                .isPositive();
        assertThat(paths.at("/~1api~1v1~1appointments/post/requestBody/content/application~1json/examples").size())
                .isPositive();
        assertThat(paths.at("/~1api~1v1~1pets~1{petId}~1visits/post/requestBody/content/application~1json/examples")
                .size()).isPositive();
        assertThat(paths.at("/~1api~1v1~1pets~1{petId}~1vaccinations/post/requestBody/content/application~1json/examples")
                .size()).isPositive();

        assertThat(root.get("components").get("schemas").toString())
                .doesNotContain("passwordHash")
                .doesNotContain("tokenHash");
        assertThat(root.at("/components/schemas/ProblemDetail").isMissingNode()).isFalse();

        String yaml = mockMvc.perform(get("/v3/api-docs.yaml"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(yaml).contains("openapi: 3.0.");
        assertThat(yaml).contains("/api/v1/pets/{petId}/visits/page:");

        Path out = Path.of("docs", "openapi.yaml");
        Files.createDirectories(out.getParent());
        Files.writeString(out, yaml, StandardCharsets.UTF_8);
    }
}
