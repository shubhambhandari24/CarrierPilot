package com.carrierpilot.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "CareerPilot API",
        version = "1.0",
        description = "Job Application Tracking System - Multi-Tenant REST API",
        contact = @Contact(
            name = "Shubham Bhandari",
            email = "shubham@carrierpilot.com"
        )
    ),
    // Tells Swagger that endpoints use the "bearerAuth" scheme defined below
    security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Paste ONLY your JWT token here (Swagger adds 'Bearer ' automatically)"
)
public class SwaggerConfig {
    // Annotations handle all configuration automatically!
//	swagger ui are used to test and shows whata er the restapia nd how many endpoints do i have in this projecrt.
//	Swagger UI Implementation was acquired by AI
}