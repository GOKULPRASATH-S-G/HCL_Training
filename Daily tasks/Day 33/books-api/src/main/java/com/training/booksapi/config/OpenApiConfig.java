package com.training.booksapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Top-level API information shown at the top of Swagger UI and in openapi.json.
 * Operation-level docs (summaries, examples, error responses) live on the controllers.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI booksOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Books API")
                .version("1.0.0")
                .description("Create, search, update and delete books and browse their authors. "
                        + "Responses are JSON by default, or XML when the Accept header asks for it. "
                        + "Every error is an RFC 7807 ProblemDetail; a validation failure lists each invalid field.")
                .contact(new Contact().name("Training group")));
    }
}
