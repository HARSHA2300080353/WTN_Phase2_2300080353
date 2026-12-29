package com.shopverse.product.client;

import com.shopverse.product.dto.AuthUser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(
            @Value("${auth.service.url}") String authServiceUrl) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.restClient = RestClient.builder()
                .baseUrl(authServiceUrl)
                .requestFactory(factory)
                .build();
    }

    public AuthUser validateToken(String authorizationHeader) {

        try {

            AuthUser user = restClient.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.AUTHORIZATION,
                            authorizationHeader)
                    .retrieve()
                    .body(AuthUser.class);

            if (user == null || user.id() == null
                    || user.email() == null
                    || user.name() == null
                    || user.role() == null) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid user information");
            }

            if (!"CUSTOMER".equals(user.role())
                    && !"ADMIN".equals(user.role())) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid user role");
            }

            return user;

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 401
                    || ex.getStatusCode().value() == 403) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid or expired token");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Auth Service is unavailable");

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to Auth Service");
        }
    }
}