package com.shopverse.notification.security;

import com.shopverse.notification.client.AuthClient;
import com.shopverse.notification.dto.AuthUser;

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

                return path.equals("/api/notifications/status")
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

                AuthUser user;

                try {

                        user = authClient.validateToken(authorization);

                } catch (ResponseStatusException e) {

                        SecurityContextHolder.clearContext();

                        response.setStatus(e.getStatusCode().value());
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");

                        if (e.getStatusCode().value() == 503) {

                                response.getWriter().write(
                                                "{\"message\":\"Auth Service unavailable\"}");

                        } else {

                                response.getWriter().write(
                                                "{\"message\":\"Invalid or expired token\"}");
                        }

                        return;
                }

                String role = user.role();

                if (!role.startsWith("ROLE_")) {
                        role = "ROLE_" + role;
                }

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                List.of(
                                                new SimpleGrantedAuthority(role)));

                SecurityContextHolder.getContext()
                                .setAuthentication(authentication);

                filterChain.doFilter(request, response);
        }
}