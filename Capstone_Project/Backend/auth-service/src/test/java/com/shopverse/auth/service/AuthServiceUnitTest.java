package com.shopverse.auth.service;

import com.shopverse.auth.dto.LoginRequest;
import com.shopverse.auth.dto.RegisterRequest;
import com.shopverse.auth.entity.Role;
import com.shopverse.auth.entity.User;
import com.shopverse.auth.repository.UserRepository;
import com.shopverse.auth.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCustomerSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "Test Customer",
                "TEST@example.com",
                "TestPassword@123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("TestPassword@123"))
                .thenReturn("encoded-password");

        when(jwtService.generateToken(any(User.class)))
                .thenReturn("unit-test-token");

        assertNotNull(authService.register(request));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("Test Customer", savedUser.getName());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
    }

    @Test
    void rejectDuplicateRegistration() {

        RegisterRequest request = new RegisterRequest(
                "Test Customer",
                "test@example.com",
                "TestPassword@123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request));

        assertEquals(409, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void loginSuccessfully() {

        User user = new User();

        user.setName("Test Customer");
        user.setEmail("test@example.com");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmailForUpdate(
                "test@example.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(user))
                .thenReturn("unit-test-token");

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "TestPassword@123");

        assertNotNull(authService.login(request));

        verify(authenticationManager).authenticate(any());
        verify(jwtService).generateToken(user);
    }

    @Test
    void rejectInvalidLoginCredentials() {

        when(userRepository.findByEmailForUpdate(anyString()))
                .thenReturn(Optional.empty());

        when(authenticationManager.authenticate(any()))
                .thenThrow(
                        new BadCredentialsException(
                                "Invalid credentials"));

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "WrongPassword@123");

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request));

        verifyNoInteractions(jwtService);
    }

    @Test
    void rejectMissingUserProfile() {

        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.getProfile("missing@example.com"));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void rejectPasswordExceedingBcryptLimit() {

        RegisterRequest request = new RegisterRequest(
                "Test Customer",
                "test@example.com",
                "A".repeat(73));

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any(User.class));
    }
}