package com.petportal.common.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Application-wide Clock bean and OpenAPI Bearer JWT documentation. */
@Configuration
@SecurityScheme(
        name = AppConfig.BEARER_AUTH_SCHEME,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT Bearer access token obtained from /api/v1/auth/login or /api/v1/auth/refresh"
)
public class AppConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";

    /** UTC clock, injected wherever "now" is needed so tests can control time. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public OpenAPI petPortalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pet Adoption & Veterinary Clinic Portal API")
                        .version("1.0")
                        .description("RESTful API for managing pet listings, adoption applications, home visits, "
                                + "veterinary appointments, medical visit records, vaccinations, and role-based user access.")
                        .contact(new Contact()
                                .name("Pet Portal API Support")
                                .email("support@petportal.example")
                                .url("https://petportal.example/docs")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH_SCHEME));
    }
}
