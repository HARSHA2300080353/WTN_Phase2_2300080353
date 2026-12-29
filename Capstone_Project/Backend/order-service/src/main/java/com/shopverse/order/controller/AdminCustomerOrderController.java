package com.shopverse.order.controller;

import com.shopverse.order.dto.OrderSummaryResponse;
import com.shopverse.order.dto.PageResponse;
import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.service.OrderService;

import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/admin/customers")
public class AdminCustomerOrderController {

    private final OrderService orderService;

    public AdminCustomerOrderController(
            OrderService orderService) {

        this.orderService = orderService;
    }

    @GetMapping("/{userId}/orders")
    public PageResponse<OrderSummaryResponse> getCustomerOrders(

            @PathVariable("userId") @Positive Long userId,

            @RequestParam(name = "status", required = false) OrderStatus status,

            @RequestParam(name = "page", defaultValue = "0") int page,

            @RequestParam(name = "size", defaultValue = "10") int size) {

        return orderService.getMyOrders(
                userId,
                status,
                Math.max(0, page),
                Math.max(1, Math.min(size, 100)));
    }
}