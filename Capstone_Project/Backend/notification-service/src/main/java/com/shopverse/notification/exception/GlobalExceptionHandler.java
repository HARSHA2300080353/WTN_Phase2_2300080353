package com.shopverse.notification.exception;

import com.shopverse.notification.dto.MessageResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<MessageResponse> handleResponseStatusException(
            ResponseStatusException exception) {

        String message = exception.getReason();

        if (message == null) {

            message = "Request could not be completed";
        }

        return ResponseEntity

                .status(exception.getStatusCode())

                .body(new MessageResponse(message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()

                .getFieldErrors()

                .forEach(error ->

                errors.put(
                        error.getField(),
                        error.getDefaultMessage()));

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "message",
                "Validation failed");

        response.put(
                "errors",
                errors);

        return ResponseEntity

                .status(HttpStatus.BAD_REQUEST)

                .body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<MessageResponse> handleInvalidJson(
            HttpMessageNotReadableException exception) {

        return ResponseEntity

                .badRequest()

                .body(new MessageResponse(
                        "Invalid JSON request"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MessageResponse> handleInvalidParameter(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity

                .badRequest()

                .body(new MessageResponse(
                        "Invalid request parameter: "
                                + exception.getName()));
    }
}