package com.swasthyapath.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI swasthyaPathOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("SwasthyaPath REST API")
                        .version("1.0.0")
                        .description("Healthcare Navigation and Patient Coordination Platform modular monolith API. " +
                                "Provides endpoints for discovery, verified provider credentials, facility management, " +
                                "and transactional appointment scheduling.")
                        .contact(new Contact()
                                .name("SwasthyaPath Engineering Team")
                                .url("https://github.com/SwasthyaPath"))
                        .license(new License()
                                .name("Preliminary Prototype Evaluation License")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT Bearer token to access secured endpoints.")))
                .tags(List.of(
                        new Tag().name("Health").description("System operational and health check endpoints"),
                        new Tag().name("Identity").description("User accounts, authentication, and role authorization"),
                        new Tag().name("Patient").description("Patient profile management and demographic preferences"),
                        new Tag().name("Provider").description("Doctor profiles, qualifications, and verification status"),
                        new Tag().name("Clinic").description("Healthcare facilities, locations, and provider affiliations"),
                        new Tag().name("Discovery").description("Search and filtering for verified specialists and clinics"),
                        new Tag().name("Appointment").description("Availability scheduling, slots, and transactional booking"),
                        new Tag().name("Document").description("Patient document metadata and access-controlled records"),
                        new Tag().name("Notification").description("In-application and communication alerts"),
                        new Tag().name("Journey").description("Facility navigation links and travel guidance"),
                        new Tag().name("AI Integration").description("Decoupled natural-language navigation and specialty assistance")
                ));
    }
}
