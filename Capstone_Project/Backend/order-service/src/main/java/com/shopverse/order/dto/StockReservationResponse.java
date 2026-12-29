package com.shopverse.order.dto;

import java.time.LocalDateTime;

public record StockReservationResponse(
        Long id,
        Long orderId,
        Long productId,
        int quantity,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}