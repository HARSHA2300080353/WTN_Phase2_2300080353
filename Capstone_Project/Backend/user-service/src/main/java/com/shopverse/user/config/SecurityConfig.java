package com.shopverse.user.config;

import com.shopverse.user.security.JwtAuthenticationFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtFilter;

        public SecurityConfig(JwtAuthenticationFilter jwtFilter) {

                this.jwtFilter = jwtFilter;
        }

        @Bean
        public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration() {

                FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(jwtFilter);

                registration.setEnabled(false);

                return registration;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http) throws Exception {

                http
                                .csrf(csrf -> csrf.disable())

                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))

                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers(
                                                                "/api/users/status",
                                                                "/actuator/health",
                                                                "/swagger-ui.html",
                                                                "/swagger-ui/**",
                                                                "/v3/api-docs",
                                                                "/v3/api-docs/**",
                                                                "/v3/api-docs.yaml")
                                                .permitAll()

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/users/admin/customers/*/profile",
                                                                "/api/users/admin/customers/*/addresses")
                                                .hasRole("ADMIN")

                                                .requestMatchers(
                                                                "/api/users/admin",
                                                                "/api/users/admin/**")
                                                .denyAll()

                                                .requestMatchers("/api/users/**")
                                                .hasRole("CUSTOMER")

                                                .anyRequest()
                                                .authenticated())

                                .exceptionHandling(exception -> exception

                                                .authenticationEntryPoint(
                                                                (request, response, error) -> {

                                                                        response.setStatus(401);

                                                                        response.setContentType(
                                                                                        "application/json");

                                                                        response.getWriter().write(
                                                                                        "{\"message\":\"Authentication required\"}");
                                                                })

                                                .accessDeniedHandler(
                                                                (request, response, error) -> {

                                                                        response.setStatus(403);

                                                                        response.setContentType(
                                                                                        "application/json");

                                                                        response.getWriter().write(
                                                                                        "{\"message\":\"Access denied\"}");
                                                                }))

                                .addFilterBefore(
                                                jwtFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}