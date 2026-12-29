
package com.shopverse.auth.controller;

import com.shopverse.auth.dto.*;
import com.shopverse.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {

        return Map.of(
                "application", "ShopVerse",
                "service", "auth-service",
                "status", "UP",
                "port", 8081);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request));
    }

    @GetMapping("/me")
    public Map<String, Object> profile(Principal principal) {

        return authService.getProfile(principal.getName());
    }

    @GetMapping("/validate")
    public Map<String, Object> validate(Principal principal) {

        return Map.of(
                "valid", true,
                "email", principal.getName());
    }

    @GetMapping("/admin/dashboard")
    public Map<String, String> adminDashboard() {

        return Map.of(
                "message", "Welcome to ShopVerse Admin Dashboard",
                "role", "ADMIN");
    }
}
