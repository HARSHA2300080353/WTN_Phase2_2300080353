package com.shopverse.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CartItemInfo(
        Long id,
        Long productId,
        String sku,
        String productName,
        String brand,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal,
        int availableQuantity,
        boolean available,
        boolean active,
        String message,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}