package com.shopverse.payment.controller;

import com.shopverse.payment.dto.*;
import com.shopverse.payment.entity.PaymentStatus;
import com.shopverse.payment.service.PaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments/admin")
public class AdminPaymentController {

        private final PaymentService paymentService;

        public AdminPaymentController(
                        PaymentService paymentService) {

                this.paymentService = paymentService;
        }

        @GetMapping
        public ResponseEntity<PageResponse<PaymentResponse>> getPayments(

                        @AuthenticationPrincipal AuthUser admin,

                        @RequestParam(required = false) PaymentStatus status,

                        @RequestParam(defaultValue = "0") int page,

                        @RequestParam(defaultValue = "10") int size) {

                return ResponseEntity.ok(
                                paymentService.getAdminPayments(
                                                admin,
                                                status,
                                                page,
                                                size));
        }

        @GetMapping("/orders/{orderId}")
        public ResponseEntity<PaymentResponse> getPayment(

                        @AuthenticationPrincipal AuthUser admin,

                        @PathVariable Long orderId) {

                return ResponseEntity.ok(
                                paymentService.getAdminPayment(
                                                admin,
                                                orderId));
        }

        @GetMapping("/orders/{orderId}/transactions")
        public ResponseEntity<List<PaymentTransactionResponse>> getTransactions(

                        @AuthenticationPrincipal AuthUser admin,

                        @PathVariable Long orderId) {

                return ResponseEntity.ok(
                                paymentService.getAdminTransactions(
                                                admin,
                                                orderId));
        }

        @PostMapping("/orders/{orderId}/retry-sync")
        public ResponseEntity<PaymentResponse> retrySynchronization(

                        @AuthenticationPrincipal AuthUser admin,

                        @PathVariable Long orderId) {

                return ResponseEntity.ok(
                                paymentService.retryAdminSynchronization(
                                                admin,
                                                orderId));
        }
}