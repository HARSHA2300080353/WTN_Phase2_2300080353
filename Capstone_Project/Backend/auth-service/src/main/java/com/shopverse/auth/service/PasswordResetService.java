package com.shopverse.auth.service;

import com.shopverse.auth.dto.ResetPasswordRequest;
import com.shopverse.auth.entity.PasswordResetToken;
import com.shopverse.auth.entity.User;
import com.shopverse.auth.repository.PasswordResetTokenRepository;
import com.shopverse.auth.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Value("${app.password-reset.expiry-minutes:15}")
    private long expiryMinutes;

    @Value("${app.password-reset.frontend-url}")
    private String frontendUrl;

    @Value("${app.password-reset.from-email}")
    private String fromEmail;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Transactional
    public void requestPasswordReset(String requestedEmail) {

        String email = requestedEmail.trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmailForUpdate(email)
                .orElse(null);

        if (user == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        PasswordResetToken resetToken = tokenRepository.findByUserIdForUpdate(user.getId())
                .orElseGet(PasswordResetToken::new);

        if (resetToken.getCreatedAt() != null
                && resetToken.getCreatedAt()
                        .plusSeconds(60).isAfter(now)) {
            return;
        }

        String rawToken = generateToken();

        resetToken.setUserId(user.getId());
        resetToken.setTokenHash(hashToken(rawToken));
        resetToken.setCreatedAt(now);
        resetToken.setExpiresAt(now.plusMinutes(expiryMinutes));
        resetToken.setUsedAt(null);

        tokenRepository.save(resetToken);

        String resetLink = frontendUrl + "?token=" + rawToken;

        String message = "Hello " + user.getName() + ",\n\n"
                + "We received a request to reset your ShopVerse password.\n\n"
                + "Reset your password using this link:\n"
                + resetLink + "\n\n"
                + "This link expires in " + expiryMinutes + " minutes.\n\n"
                + "If you did not request a password reset, ignore this email.\n\n"
                + "Regards,\nShopVerse Team";

        sendAfterCommit(
                user.getEmail(),
                "ShopVerse - Reset Your Password",
                message);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {

        if (!request.newPassword().equals(
                request.confirmPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match");
        }

        if (request.newPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds 72 UTF-8 bytes");
        }

        if (!request.token().matches("[A-Za-z0-9_-]{43}")) {
            throw invalidToken();
        }

        String tokenHash = hashToken(request.token());

        Long userId = tokenRepository
                .findUserIdByTokenHash(tokenHash)
                .orElseThrow(this::invalidToken);

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(this::invalidToken);

        PasswordResetToken resetToken = tokenRepository.findByUserIdForUpdate(userId)
                .orElseThrow(this::invalidToken);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (!resetToken.getTokenHash().equals(tokenHash)
                || resetToken.getUsedAt() != null
                || !resetToken.getExpiresAt().isAfter(now)) {

            throw invalidToken();
        }

        user.setPassword(
                passwordEncoder.encode(request.newPassword()));

        user.incrementTokenVersion();

        resetToken.setUsedAt(now);

        userRepository.save(user);
        tokenRepository.save(resetToken);

        sendAfterCommit(
                user.getEmail(),
                "ShopVerse - Password Changed",
                "Hello " + user.getName() + ",\n\n"
                        + "Your ShopVerse password has been successfully changed.\n"
                        + "You can now log in using your new password.\n\n"
                        + "If you did not perform this action, contact support.\n\n"
                        + "Regards,\nShopVerse Team");
    }

    private String generateToken() {

        byte[] bytes = new byte[32];

        RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(
                            token.getBytes(StandardCharsets.UTF_8)));

        } catch (NoSuchAlgorithmException ex) {

            throw new IllegalStateException(
                    "Token hashing unavailable", ex);
        }
    }

    private ResponseStatusException invalidToken() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or expired password reset token");
    }

    private void sendAfterCommit(
            String recipient,
            String subject,
            String text) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            SimpleMailMessage message = new SimpleMailMessage();

                            message.setFrom(fromEmail);
                            message.setTo(recipient);
                            message.setSubject(subject);
                            message.setText(text);

                            mailSender.send(message);

                            log.info("Password recovery email sent");

                        } catch (RuntimeException ex) {

                            log.warn("Password recovery email delivery failed");
                        }
                    }
                });
    }
}