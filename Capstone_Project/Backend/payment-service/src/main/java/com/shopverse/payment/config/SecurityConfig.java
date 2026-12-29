package com.shopverse.payment.config;

import com.shopverse.payment.security.JwtAuthenticationFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter) {

        this.jwtFilter = jwtFilter;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> disableFilterRegistration() {

        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>();

        registration.setFilter(jwtFilter);
        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml")
                        .permitAll()
                        .requestMatchers(
                                "/api/payments/status",
                                "/actuator/health")
                        .permitAll()

                        .requestMatchers(
                                "/api/payments/internal",
                                "/api/payments/internal/**")
                        .denyAll()

                        .requestMatchers(
                                "/api/payments/admin",
                                "/api/payments/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                "/api/payments",
                                "/api/payments/**")
                        .hasRole("CUSTOMER")

                        .anyRequest().denyAll())

                .exceptionHandling(exceptions -> exceptions

                        .authenticationEntryPoint(
                                (request, response, exception) -> {

                                    response.setStatus(401);
                                    response.setContentType(
                                            "application/json");

                                    response.getWriter().write(
                                            "{\"message\":\"Authentication required\"}");
                                })

                        .accessDeniedHandler(
                                (request, response, exception) -> {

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