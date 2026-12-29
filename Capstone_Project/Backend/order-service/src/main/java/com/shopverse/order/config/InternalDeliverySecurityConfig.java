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
public class InternalDeliverySecurityConfig {

    private static final String BASE_PATH = "/internal/delivery/**";

    private final byte[] expectedKey;

    public InternalDeliverySecurityConfig(
            @Value("${SHOPVERSE_DELIVERY_INTERNAL_KEY:}") String internalKey) {

        this.expectedKey = internalKey.getBytes(
                StandardCharsets.UTF_8);
    }

    @Bean
    @Order(2)
    public SecurityFilterChain internalDeliveryFilterChain(
            HttpSecurity http) throws Exception {

        OncePerRequestFilter deliveryFilter = new OncePerRequestFilter() {

            @Override
            protected void doFilterInternal(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    FilterChain filterChain)
                    throws ServletException, IOException {

                List<String> headers = Collections.list(
                        request.getHeaders(
                                "X-Delivery-Service-Key"));

                boolean valid = expectedKey.length >= 32
                        && headers.size() == 1
                        && MessageDigest.isEqual(
                                expectedKey,
                                headers.get(0).getBytes(
                                        StandardCharsets.UTF_8));

                if (!valid) {

                    SecurityContextHolder.clearContext();

                    response.setStatus(401);

                    response.setContentType(
                            "application/json");

                    response.getWriter().write(
                            "{\"message\":\"Invalid delivery service credentials\"}");

                    return;
                }

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        "delivery-service",
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_DELIVERY_SERVICE")));

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                filterChain.doFilter(request, response);
            }
        };

        http
                .securityMatcher(BASE_PATH)

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.GET,
                                "/internal/delivery/orders/eligible",
                                "/internal/delivery/orders/*")
                        .hasRole("DELIVERY_SERVICE")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/internal/delivery/orders/*/status")
                        .hasRole("DELIVERY_SERVICE")

                        .anyRequest().denyAll())

                .addFilterBefore(
                        deliveryFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}