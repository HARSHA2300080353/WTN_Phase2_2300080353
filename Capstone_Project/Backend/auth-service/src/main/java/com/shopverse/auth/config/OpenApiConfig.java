package com.shopverse.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OpenApiCustomizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopVerseAuthOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("ShopVerse - Auth Service API")
                        .description(
                                "Customer registration, authentication, "
                                        + "JWT authorization and password recovery APIs.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ShopVerse Development Team")))

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList("bearerAuth"));
    }

    @Bean
    public OpenApiCustomizer publicAuthEndpoints() {

        Set<String> publicPaths = Set.of(
                "/api/auth/register",
                "/api/auth/login",
                "/api/auth/status",
                "/api/auth/forgot-password",
                "/api/auth/reset-password");

        return openApi -> {

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().forEach((path, pathItem) -> {

                if (publicPaths.contains(path)) {

                    pathItem.readOperations().forEach(
                            operation -> operation.setSecurity(List.of()));
                }
            });
        };
    }
}