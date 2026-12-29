package com.shopverse.payment.client;

import com.shopverse.payment.dto.AuthUser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class AuthClient {

        private final RestClient restClient;

        public AuthClient(
                        @Value("${auth.service.url}") String baseUrl) {

                JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                                HttpClient.newBuilder()
                                                .connectTimeout(Duration.ofSeconds(3))
                                                .build());

                factory.setReadTimeout(Duration.ofSeconds(5));

                this.restClient = RestClient.builder()
                                .baseUrl(baseUrl)
                                .requestFactory(factory)
                                .build();
        }

        public AuthUser validateToken(String authorizationHeader) {

                try {

                        AuthUser user = restClient.get()
                                        .uri("/api/auth/me")
                                        .header("Authorization", authorizationHeader)
                                        .retrieve()
                                        .body(AuthUser.class);

                        if (user == null
                                        || user.id() == null
                                        || user.name() == null
                                        || user.email() == null
                                        || !("CUSTOMER".equals(user.role())
                                                        || "ADMIN".equals(user.role()))) {

                                throw new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "Invalid authentication response");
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
                                        "Authentication service unavailable");

                } catch (ResponseStatusException ex) {
                        throw ex;

                } catch (Exception ex) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Authentication service unavailable");
                }
        }
}