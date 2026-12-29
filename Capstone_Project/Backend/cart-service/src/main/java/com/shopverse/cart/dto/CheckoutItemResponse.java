package com.shopverse.cart.dto;

import java.math.BigDecimal;

public record CheckoutItemResponse(

        Long productId,

        String productName,

        int requestedQuantity,

        int availableQuantity,

        BigDecimal unitPrice,

        BigDecimal subtotal,

        boolean valid,

        String message

) {
}