package com.shopverse.order.dto;

import com.shopverse.order.entity.OrderStatus;

import java.time.LocalDateTime;

public record OrderStatusHistoryResponse(
        Long id,
        OrderStatus previousStatus,
        OrderStatus status,
        String description,
        String changedBy,
        LocalDateTime changedAt) {
}