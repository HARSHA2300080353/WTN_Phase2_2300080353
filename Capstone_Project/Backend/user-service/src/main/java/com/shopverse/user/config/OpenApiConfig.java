package com.shopverse.user.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OpenApiCustomizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopVerseUserOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("ShopVerse - User Service API")
                        .description(
                                "Customer profile and address management APIs")
                        .version("1.0.0"))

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
    public OpenApiCustomizer publicEndpoints() {

        return openApi -> {

            if (openApi.getPaths() != null
                    && openApi.getPaths().containsKey(
                            "/api/users/status")) {

                openApi.getPaths()
                        .get("/api/users/status")
                        .readOperations()
                        .forEach(operation -> operation.setSecurity(List.of()));
            }
        };
    }
}