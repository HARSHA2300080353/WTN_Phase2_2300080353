package com.shopverse.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutValidationResponse(

        Long cartId,

        Long userId,

        boolean valid,

        int totalItems,

        int totalQuantity,

        BigDecimal totalAmount,

        List<CheckoutItemResponse> items,

        List<String> errors,

        String message

) {
}