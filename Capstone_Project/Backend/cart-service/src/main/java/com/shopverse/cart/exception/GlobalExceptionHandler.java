package com.shopverse.cart.exception;

import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidationException(
                        MethodArgumentNotValidException ex) {

                Map<String, String> errors = new LinkedHashMap<>();

                ex.getBindingResult()
                                .getFieldErrors()
                                .forEach(error -> errors.put(
                                                error.getField(),
                                                error.getDefaultMessage()));

                Map<String, Object> response = new LinkedHashMap<>();

                response.put("timestamp", LocalDateTime.now());
                response.put("status", 400);
                response.put("message", "Validation failed");
                response.put("errors", errors);

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<Map<String, Object>> handleResponseStatusException(
                        ResponseStatusException ex) {

                String message = ex.getReason() != null
                                ? ex.getReason()
                                : "Request failed";

                return buildResponse(
                                ex.getStatusCode().value(),
                                message);
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<Map<String, Object>> handleDataIntegrityException(
                        DataIntegrityViolationException ex) {

                return buildResponse(
                                409,
                                "Duplicate record or database constraint violation");
        }

        @ExceptionHandler({
                        OptimisticLockException.class,
                        OptimisticLockingFailureException.class,
                        PessimisticLockingFailureException.class
        })
        public ResponseEntity<Map<String, Object>> handleLockingException(Exception ex) {

                return buildResponse(
                                409,
                                "Cart or wishlist was modified concurrently. Please retry");
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<Map<String, Object>> handleInvalidJson(
                        HttpMessageNotReadableException ex) {

                return buildResponse(
                                400,
                                "Invalid or malformed JSON request");
        }

        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<Map<String, Object>> handleTypeMismatch(
                        MethodArgumentTypeMismatchException ex) {

                return buildResponse(
                                400,
                                "Invalid value for parameter: " + ex.getName());
        }

        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<Map<String, Object>> handleConstraintViolation(
                        ConstraintViolationException ex) {

                return buildResponse(
                                400,
                                "Request constraint validation failed");
        }

        @ExceptionHandler(HandlerMethodValidationException.class)
        public ResponseEntity<Map<String, Object>> handleMethodValidation(
                        HandlerMethodValidationException ex) {

                if (ex.isForReturnValue()) {

                        return buildResponse(
                                        500,
                                        "Response validation failed");
                }

                return buildResponse(
                                400,
                                "Invalid request parameters");
        }

        private ResponseEntity<Map<String, Object>> buildResponse(int status, String message) {

                Map<String, Object> response = new LinkedHashMap<>();

                response.put("timestamp", LocalDateTime.now());
                response.put("status", status);
                response.put("message", message);

                return ResponseEntity
                                .status(status)
                                .body(response);
        }
}