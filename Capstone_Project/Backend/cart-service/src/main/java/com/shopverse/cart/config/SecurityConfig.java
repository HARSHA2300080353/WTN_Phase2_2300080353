package com.shopverse.cart.config;

import com.shopverse.cart.security.JwtAuthenticationFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfig(
                        JwtAuthenticationFilter jwtAuthenticationFilter) {

                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        @Bean
        public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration() {

                FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>();

                registration.setFilter(jwtAuthenticationFilter);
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

                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(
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
                                                                "/api/cart/status",
                                                                "/actuator/health")
                                                .permitAll()

                                                .requestMatchers(
                                                                "/api/cart/internal/**",
                                                                "/api/wishlist/internal/**")
                                                .denyAll()

                                                .requestMatchers(
                                                                "/api/cart",
                                                                "/api/cart/**",
                                                                "/api/wishlist",
                                                                "/api/wishlist/**")
                                                .hasRole("CUSTOMER")

                                                .anyRequest().denyAll())

                                .exceptionHandling(exception -> exception

                                                .authenticationEntryPoint(
                                                                (request, response, ex) -> {

                                                                        response.setStatus(401);
                                                                        response.setContentType(
                                                                                        "application/json");

                                                                        response.getWriter().write(
                                                                                        "{\"message\":\"Authentication required\"}");
                                                                })

                                                .accessDeniedHandler(
                                                                (request, response, ex) -> {

                                                                        response.setStatus(403);
                                                                        response.setContentType(
                                                                                        "application/json");

                                                                        response.getWriter().write(
                                                                                        "{\"message\":\"Access denied\"}");
                                                                }))

                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}