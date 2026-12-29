package com.shopverse.order.dto;

import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        Long userId,
        String customerName,
        String customerEmail,
        List<OrderItemResponse> items,
        OrderAddressResponse shippingAddress,
        int totalItems,
        int totalQuantity,
        BigDecimal subtotal,
        BigDecimal shippingCharge,
        BigDecimal totalAmount,
        String currency,
        OrderStatus status,
        PaymentStatus paymentStatus,
        String paymentReference,
        String cancellationReason,
        boolean inventoryReserved,
        boolean inventoryConfirmed,
        List<OrderStatusHistoryResponse> statusHistory,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime confirmedAt,
        LocalDateTime cancelledAt) {
}