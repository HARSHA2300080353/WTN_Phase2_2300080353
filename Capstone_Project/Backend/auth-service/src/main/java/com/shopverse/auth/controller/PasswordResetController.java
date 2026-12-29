package com.shopverse.auth.controller;

import com.shopverse.auth.dto.ForgotPasswordRequest;
import com.shopverse.auth.dto.ResetPasswordRequest;
import com.shopverse.auth.dto.PasswordResetResponse;
import com.shopverse.auth.service.PasswordResetService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetController.class);

    private final PasswordResetService passwordResetService;
    private final Executor passwordResetExecutor;

    public PasswordResetController(
            PasswordResetService passwordResetService,
            @Qualifier("passwordResetExecutor") Executor passwordResetExecutor) {

        this.passwordResetService = passwordResetService;
        this.passwordResetExecutor = passwordResetExecutor;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<PasswordResetResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        try {

            passwordResetExecutor.execute(() -> {

                try {
                    passwordResetService.requestPasswordReset(
                            request.email());

                } catch (RuntimeException ex) {
                    log.warn("Password recovery request failed");
                }
            });

        } catch (RejectedExecutionException ex) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many requests. Please try again later.");
        }

        return ResponseEntity.accepted().body(
                new PasswordResetResponse(
                        "If the email is registered, a password reset link will be sent."));
    }

    @PostMapping("/reset-password")
    public PasswordResetResponse resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return new PasswordResetResponse(
                "Password reset successful. Please log in.");
    }
}