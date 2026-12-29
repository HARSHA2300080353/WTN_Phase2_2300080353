package com.shopverse.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartInfo(
        Long cartId,
        Long userId,
        List<CartItemInfo> items,
        int totalItems,
        int totalQuantity,
        BigDecimal totalAmount,
        boolean checkoutEligible,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}