package com.shopverse.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(

        Long cartId,

        Long userId,

        List<CartItemResponse> items,

        int totalItems,

        int totalQuantity,

        BigDecimal totalAmount,

        boolean checkoutEligible,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}