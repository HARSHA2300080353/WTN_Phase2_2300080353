package com.shopverse.delivery.client;

import com.shopverse.delivery.dto.AuthUser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(
            @Value("${auth.service.url}") String authServiceUrl) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(authServiceUrl)
                .requestFactory(factory)
                .build();
    }

    public AuthUser validateToken(String authorization) {

        try {

            AuthUser user = restClient.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(AuthUser.class);

            if (user == null
                    || user.id() == null
                    || user.id() <= 0
                    || user.email() == null
                    || user.email().isBlank()
                    || user.role() == null) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid authenticated user");
            }

            if (!"CUSTOMER".equals(user.role())
                    && !"ADMIN".equals(user.role())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Invalid user role");
            }

            return user;

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 401
                    || e.getStatusCode().value() == 403) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid or expired token");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Auth Service unavailable");

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to Auth Service");
        }
    }
}