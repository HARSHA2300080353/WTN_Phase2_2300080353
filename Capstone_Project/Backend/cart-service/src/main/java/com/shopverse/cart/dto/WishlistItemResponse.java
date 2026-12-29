package com.shopverse.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WishlistItemResponse(

        Long id,

        Long productId,

        String sku,

        String productName,

        String brand,

        String imageUrl,

        BigDecimal price,

        int availableQuantity,

        boolean inStock,

        boolean active,

        LocalDateTime createdAt

) {
}