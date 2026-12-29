package com.shopverse.auth.service;

import com.shopverse.auth.dto.ResetPasswordRequest;
import com.shopverse.auth.entity.PasswordResetToken;
import com.shopverse.auth.entity.User;
import com.shopverse.auth.repository.PasswordResetTokenRepository;
import com.shopverse.auth.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private PasswordResetService passwordResetService;

    @Test
    void rejectPasswordMismatch() {

        ResetPasswordRequest request = new ResetPasswordRequest(
                "A".repeat(43),
                "NewPassword@123",
                "WrongPassword@123");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(request));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rejectInvalidTokenFormat() {

        ResetPasswordRequest request = new ResetPasswordRequest(
                "invalid-token",
                "NewPassword@123",
                "NewPassword@123");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(request));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(tokenRepository);
    }

    @Test
    void rejectUnknownResetToken() {

        when(tokenRepository.findUserIdByTokenHash(anyString()))
                .thenReturn(Optional.empty());

        ResetPasswordRequest request = new ResetPasswordRequest(
                "A".repeat(43),
                "NewPassword@123",
                "NewPassword@123");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(request));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void handleUnregisteredEmailWithoutSendingMail() {

        when(userRepository.findByEmailForUpdate(
                "unknown@example.com"))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(
                () -> passwordResetService.requestPasswordReset(
                        "unknown@example.com"));

        verifyNoInteractions(tokenRepository);
        verifyNoInteractions(mailSender);
    }

    @Test
    void preventRepeatedResetEmailWithinCooldown() {

        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setCreatedAt(
                LocalDateTime.now(ZoneOffset.UTC));

        when(userRepository.findByEmailForUpdate(
                "test@example.com"))
                .thenReturn(Optional.of(user));

        when(tokenRepository.findByUserIdForUpdate(1L))
                .thenReturn(Optional.of(resetToken));

        passwordResetService.requestPasswordReset(
                "test@example.com");

        verify(tokenRepository, never())
                .save(any(PasswordResetToken.class));

        verifyNoInteractions(mailSender);
    }

    @Test
    void resetPasswordAndInvalidatePreviousTokens()
            throws Exception {

        String rawToken = "A".repeat(43);

        String tokenHash = java.util.HexFormat.of()
                .formatHex(
                        java.security.MessageDigest
                                .getInstance("SHA-256")
                                .digest(rawToken.getBytes(
                                        java.nio.charset.StandardCharsets.UTF_8)));

        User user = new User();

        user.setName("Test Customer");
        user.setEmail("test@example.com");
        user.setPassword("old-encoded-password");

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setUserId(1L);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiresAt(
                LocalDateTime.now(ZoneOffset.UTC).plusMinutes(15));

        when(tokenRepository.findUserIdByTokenHash(tokenHash))
                .thenReturn(Optional.of(1L));

        when(userRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(user));

        when(tokenRepository.findByUserIdForUpdate(1L))
                .thenReturn(Optional.of(resetToken));

        when(passwordEncoder.encode("NewPassword@123"))
                .thenReturn("new-encoded-password");

        ResetPasswordRequest request = new ResetPasswordRequest(
                rawToken,
                "NewPassword@123",
                "NewPassword@123");

        TransactionSynchronizationManager.initSynchronization();

        try {

            passwordResetService.resetPassword(request);

            assertEquals(
                    "new-encoded-password",
                    user.getPassword());

            assertEquals(1L, user.getTokenVersion());

            assertNotNull(resetToken.getUsedAt());

            verify(userRepository).save(user);
            verify(tokenRepository).save(resetToken);

        } finally {

            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}