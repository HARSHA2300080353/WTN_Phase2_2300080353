package com.shopverse.auth;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AdminLoginDiagnosticTest {

    @Test
    void testActualAdminLogin() {

        String password = System.getenv("SHOPVERSE_RESET_PASSWORD");

        assertNotNull(password, "Admin password is missing");

        RestClient client = RestClient.create("http://127.0.0.1:8081");

        Integer status = client.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "email", "admin@example.com",
                        "password", password))
                .exchange((request, response) -> response.getStatusCode().value());

        System.out.println("LOGIN_HTTP_STATUS=" + status);

        assertEquals(200, status.intValue());
    }
}