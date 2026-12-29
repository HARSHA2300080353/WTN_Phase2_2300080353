package com.shopverse.order.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.List;

@Configuration
public class InternalPaymentSecurityConfig {

    private static final String PAYMENT_START = "/api/orders/internal/*/payment-start";

    private static final String PAYMENT_CONFIRM = "/api/orders/internal/*/payment";

    private final byte[] expectedKey;

    public InternalPaymentSecurityConfig(
            @Value("${internal.service.key}") String internalKey) {

        if (internalKey == null || internalKey.length() < 32) {

            throw new IllegalStateException(
                    "Internal service key is missing or too short");
        }

        this.expectedKey = internalKey.getBytes(StandardCharsets.UTF_8);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain internalPaymentFilterChain(
            HttpSecurity http) throws Exception {

        OncePerRequestFilter internalFilter = new OncePerRequestFilter() {

            @Override
            protected void doFilterInternal(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    FilterChain filterChain)
                    throws ServletException, IOException {

                List<String> headers = Collections.list(
                        request.getHeaders(
                                "X-Internal-Service-Key"));

                boolean valid = headers.size() == 1
                        && MessageDigest.isEqual(
                                expectedKey,
                                headers.get(0).getBytes(
                                        StandardCharsets.UTF_8));

                if (!valid) {

                    SecurityContextHolder.clearContext();

                    response.setStatus(401);
                    response.setContentType("application/json");

                    response.getWriter().write(
                            "{\"message\":\"Invalid internal service credentials\"}");

                    return;
                }

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        "payment-service",
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_PAYMENT_SERVICE")));

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                filterChain.doFilter(request, response);
            }
        };

        http
                .securityMatcher(
                        PAYMENT_START,
                        PAYMENT_CONFIRM)

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.PATCH,
                                PAYMENT_START,
                                PAYMENT_CONFIRM)
                        .hasRole("PAYMENT_SERVICE")

                        .anyRequest().denyAll())

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, error) -> {

                                    response.setStatus(401);
                                    response.setContentType(
                                            "application/json");

                                    response.getWriter().write(
                                            "{\"message\":\"Internal authentication required\"}");
                                })

                        .accessDeniedHandler(
                                (request, response, error) -> {

                                    response.setStatus(403);
                                    response.setContentType(
                                            "application/json");

                                    response.getWriter().write(
                                            "{\"message\":\"Internal access denied\"}");
                                }))

                .addFilterBefore(
                        internalFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}