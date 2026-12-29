package com.shopverse.payment.controller;

import com.shopverse.payment.dto.*;
import com.shopverse.payment.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ResponseEntity<PaymentCheckoutResponse> createPayment(

            @AuthenticationPrincipal AuthUser user,

            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,

            @Valid @RequestBody CreatePaymentRequest request) {

        return ResponseEntity.ok(
                paymentService.createPayment(
                        user,
                        authorization,
                        request));
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(

            @AuthenticationPrincipal AuthUser user,

            @Valid @RequestBody VerifyPaymentRequest request) {

        return ResponseEntity.ok(
                paymentService.verifyPayment(
                        user,
                        request));
    }

    @PostMapping("/failure")
    public ResponseEntity<PaymentResponse> reportFailure(

            @AuthenticationPrincipal AuthUser user,

            @Valid @RequestBody PaymentFailureRequest request) {

        return ResponseEntity.ok(
                paymentService.reportFailure(
                        user,
                        request));
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<PaymentResponse> getPayment(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getPayment(
                        user,
                        orderId));
    }

    @GetMapping("/my")
    public ResponseEntity<PageResponse<PaymentResponse>> getMyPayments(

            @AuthenticationPrincipal AuthUser user,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                paymentService.getMyPayments(
                        user,
                        page,
                        size));
    }

    @GetMapping("/orders/{orderId}/transactions")
    public ResponseEntity<List<PaymentTransactionResponse>> getTransactions(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getTransactions(
                        user,
                        orderId));
    }

    @PostMapping("/orders/{orderId}/retry-sync")
    public ResponseEntity<PaymentResponse> retrySynchronization(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.retrySynchronization(
                        user,
                        orderId));
    }
}