package com.shopverse.order.controller;

import com.shopverse.order.dto.*;
import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.entity.PaymentStatus;
import com.shopverse.order.service.OrderService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/admin")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(
            OrderService orderService) {

        this.orderService = orderService;
    }

    @GetMapping
    public PageResponse<OrderSummaryResponse> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return orderService.getAllOrders(
                status,
                paymentStatus,
                page,
                size);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(
            @PathVariable @Positive Long orderId) {

        return orderService.getAdminOrder(orderId);
    }

    @PatchMapping("/{orderId}/status")
    public OrderResponse updateStatus(
            @PathVariable @Positive Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return orderService.updateOrderStatus(
                orderId,
                request);
    }
}