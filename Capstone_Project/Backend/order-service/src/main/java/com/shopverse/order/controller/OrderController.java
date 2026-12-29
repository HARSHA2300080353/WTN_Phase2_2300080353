package com.shopverse.order.controller;

import com.shopverse.order.dto.*;
import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.service.OrderService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/status")
    public Map<String, String> status() {

        return Map.of(
                "service", "order-service",
                "status", "UP",
                "message", "Order Service is running");
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @AuthenticationPrincipal AuthUser user,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody PlaceOrderRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.placeOrder(
                        user,
                        request,
                        authorization));
    }

    @GetMapping
    public PageResponse<OrderSummaryResponse> getMyOrders(
            @AuthenticationPrincipal AuthUser user,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return orderService.getMyOrders(
                user.id(),
                status,
                page,
                size);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable @Positive Long orderId) {

        return orderService.getOrder(
                user.id(),
                orderId);
    }

    @PatchMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable @Positive Long orderId,
            @Valid @RequestBody CancelOrderRequest request) {

        return orderService.cancelOrder(
                user.id(),
                orderId,
                request);
    }
}