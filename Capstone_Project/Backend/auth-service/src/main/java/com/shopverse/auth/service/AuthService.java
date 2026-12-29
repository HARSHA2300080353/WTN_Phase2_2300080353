
package com.shopverse.auth.service;

import com.shopverse.auth.dto.*;
import com.shopverse.auth.entity.Role;
import com.shopverse.auth.entity.User;
import com.shopverse.auth.repository.UserRepository;
import com.shopverse.auth.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;

        public AuthService(
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtService jwtService) {

                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
                this.authenticationManager = authenticationManager;
                this.jwtService = jwtService;
        }

        @Transactional
        public AuthResponse register(RegisterRequest request) {

                String email = request.email()
                                .trim().toLowerCase(Locale.ROOT);

                if (userRepository.existsByEmail(email)) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Email already registered");
                }

                if (request.password()
                                .getBytes(StandardCharsets.UTF_8).length > 72) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Password exceeds 72 UTF-8 bytes");
                }

                User user = new User();

                user.setName(request.name().trim());
                user.setEmail(email);
                user.setPassword(
                                passwordEncoder.encode(request.password()));
                user.setRole(Role.CUSTOMER);

                userRepository.save(user);

                return buildResponse(
                                user,
                                "Registration successful");
        }

        @Transactional
        public AuthResponse login(LoginRequest request) {

                String email = request.email()
                                .trim().toLowerCase(Locale.ROOT);

                var lockedUser = userRepository.findByEmailForUpdate(email);

                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                email,
                                                request.password()));

                User user = lockedUser.orElseThrow();

                return buildResponse(user, "Login successful");
        }

        public Map<String, Object> getProfile(String email) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));

                return Map.of(
                                "userId", user.getId(),
                                "name", user.getName(),
                                "email", user.getEmail(),
                                "role", user.getRole().name());
        }

        private AuthResponse buildResponse(
                        User user, String message) {

                return new AuthResponse(
                                message,
                                user.getId(),
                                user.getName(),
                                user.getEmail(),
                                user.getRole().name(),
                                jwtService.generateToken(user),
                                "Bearer");
        }
}
