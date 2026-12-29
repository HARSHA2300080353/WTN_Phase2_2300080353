package com.shopverse.inventory.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Configuration
public class InternalSecurityConfig {

    private final String serviceKey;

    public InternalSecurityConfig(
            @Value("${internal.service.key}") String serviceKey) {

        if (serviceKey == null || serviceKey.length() < 32) {

            throw new IllegalArgumentException(
                    "Internal service key must contain "
                            + "at least 32 characters");
        }

        this.serviceKey = serviceKey;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain internalSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http.securityMatcher(request -> {

            String path = request.getServletPath();

            boolean reservationPath = path.equals("/api/inventory/reservations")
                    || path.startsWith(
                            "/api/inventory/reservations/");

            return reservationPath
                    && request.getHeader(
                            "X-Internal-Service-Key") != null;
        });

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("ORDER_SERVICE"))

                .addFilterBefore(
                        new OncePerRequestFilter() {

                            @Override
                            protected void doFilterInternal(
                                    HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
                                    throws ServletException, IOException {

                                String suppliedKey = request.getHeader(
                                        "X-Internal-Service-Key");

                                boolean valid = suppliedKey != null
                                        && MessageDigest.isEqual(
                                                serviceKey.getBytes(
                                                        StandardCharsets.UTF_8),
                                                suppliedKey.getBytes(
                                                        StandardCharsets.UTF_8));

                                if (!valid) {

                                    response.setStatus(401);
                                    response.setContentType(
                                            "application/json");

                                    response.getWriter().write(
                                            "{\"message\":"
                                                    + "\"Invalid internal service key\"}");

                                    return;
                                }

                                SecurityContextHolder.getContext()
                                        .setAuthentication(
                                                new UsernamePasswordAuthenticationToken(
                                                        "order-service",
                                                        null,
                                                        List.of(
                                                                new SimpleGrantedAuthority(
                                                                        "ROLE_ORDER_SERVICE"))));

                                chain.doFilter(request, response);
                            }
                        },
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}