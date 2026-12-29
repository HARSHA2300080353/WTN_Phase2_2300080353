package com.shopverse.product.security;

import com.shopverse.product.client.AuthClient;
import com.shopverse.product.dto.AuthUser;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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

        return path.equals("/api/products/status")
                || path.equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            AuthUser user = authClient.validateToken(authorizationHeader);

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    List.of(
                            new SimpleGrantedAuthority(
                                    "ROLE_" + user.role())));

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (ResponseStatusException ex) {

            SecurityContextHolder.clearContext();

            response.setStatus(ex.getStatusCode().value());
            response.setContentType("application/json");

            if (ex.getStatusCode().value() == 503) {

                response.getWriter().write(
                        "{\"message\":\"Auth Service is unavailable\"}");

            } else {

                response.getWriter().write(
                        "{\"message\":\"Invalid or expired token\"}");
            }

            return;
        }

        filterChain.doFilter(request, response);
    }
}