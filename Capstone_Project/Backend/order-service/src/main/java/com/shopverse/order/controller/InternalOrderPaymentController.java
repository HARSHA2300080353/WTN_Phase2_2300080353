package com.shopverse.order.controller;

import com.shopverse.order.dto.InternalPaymentStartRequest;
import com.shopverse.order.dto.OrderResponse;
import com.shopverse.order.dto.PaymentUpdateRequest;

import com.shopverse.order.service.OrderPaymentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/internal")
public class InternalOrderPaymentController {

        private final OrderPaymentService orderPaymentService;

        public InternalOrderPaymentController(
                        OrderPaymentService orderPaymentService) {

                this.orderPaymentService = orderPaymentService;
        }

        @PatchMapping("/{orderId}/payment-start")
        public ResponseEntity<OrderResponse> startPayment(
                        @PathVariable Long orderId,
                        @Valid @RequestBody InternalPaymentStartRequest request) {

                return ResponseEntity.ok(
                                orderPaymentService.startPayment(
                                                orderId,
                                                request));
        }

        @PatchMapping("/{orderId}/payment")
        public ResponseEntity<OrderResponse> confirmPayment(
                        @PathVariable Long orderId,
                        @Valid @RequestBody PaymentUpdateRequest request) {

                return ResponseEntity.ok(
                                orderPaymentService.confirmPayment(
                                                orderId,
                                                request));
        }
}