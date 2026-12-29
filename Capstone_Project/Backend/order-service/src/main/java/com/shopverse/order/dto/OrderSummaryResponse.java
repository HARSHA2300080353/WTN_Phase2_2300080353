package com.shopverse.order.dto;

import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummaryResponse(
        Long id,
        String orderNumber,
        Long userId,
        String customerName,
        int totalItems,
        int totalQuantity,
        BigDecimal totalAmount,
        String currency,
        OrderStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}