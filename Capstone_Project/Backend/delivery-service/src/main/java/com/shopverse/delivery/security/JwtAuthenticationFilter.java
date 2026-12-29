package com.shopverse.delivery.security;

import com.shopverse.delivery.client.AuthClient;
import com.shopverse.delivery.dto.AuthUser;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final AuthClient authClient;

    public JwtAuthenticationFilter(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        String path = request.getServletPath();

        return path.equals("/api/delivery/status")
                || path.equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || authorization.isBlank()) {

            filterChain.doFilter(request, response);
            return;
        }

        if (!authorization.regionMatches(
                true, 0, "Bearer ", 0, 7)
                || authorization.substring(7).isBlank()) {

            SecurityContextHolder.clearContext();

            response.setStatus(401);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"message\":\"Invalid authorization header\"}");

            return;
        }

        AuthUser user;

        try {

            String bearerToken = "Bearer " + authorization.substring(7).trim();

            user = authClient.validateToken(bearerToken);

        } catch (ResponseStatusException e) {

            SecurityContextHolder.clearContext();

            int status = e.getStatusCode().value();

            response.setStatus(status);
            response.setContentType("application/json");

            if (status == 503) {

                response.getWriter().write(
                        "{\"message\":\"Auth Service unavailable\"}");

            } else if (status == 403) {

                response.getWriter().write(
                        "{\"message\":\"Access denied\"}");

            } else {

                response.getWriter().write(
                        "{\"message\":\"Invalid or expired token\"}");
            }

            return;
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + user.role())));

        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        filterChain.doFilter(request, response);
    }
}