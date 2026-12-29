package com.shopverse.payment.security;

import com.shopverse.payment.client.AuthClient;
import com.shopverse.payment.dto.AuthUser;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

        return path.equals("/api/payments/status")
                || path.equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            AuthUser user = authClient.validateToken(authorization);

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

            int status = ex.getStatusCode().value();

            response.setStatus(status);
            response.setContentType("application/json");

            response.getWriter().write(
                    status == 401
                            ? "{\"message\":\"Invalid or expired token\"}"
                            : "{\"message\":\"Authentication service unavailable\"}");

            return;
        }

        filterChain.doFilter(request, response);
    }
}