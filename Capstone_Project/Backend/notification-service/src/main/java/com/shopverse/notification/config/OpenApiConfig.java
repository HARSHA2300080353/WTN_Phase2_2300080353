package com.shopverse.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OpenApiCustomizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name}")
    private String serviceName;

    @Bean
    public OpenAPI shopVerseOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("ShopVerse - " + serviceName + " API")
                        .description(
                                "REST API documentation for " + serviceName)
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

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().entrySet().removeIf(
                    entry -> entry.getKey().matches(
                            ".*/internal(?:/.*)?"));

            openApi.getPaths().forEach((path, pathItem) -> {

                if (path.endsWith("/status")) {

                    pathItem.readOperations().forEach(
                            operation -> operation.setSecurity(List.of()));
                }

                if ("product-service".equals(serviceName)
                        && !path.matches(".*/admin(?:/.*)?")
                        && pathItem.getGet() != null) {

                    pathItem.getGet().setSecurity(List.of());
                }

                if ("inventory-service".equals(serviceName)
                        && path.matches(
                                "/api/inventory/product/[^/]+/availability")
                        && pathItem.getGet() != null) {

                    pathItem.getGet().setSecurity(List.of());
                }
            });
        };
    }
}