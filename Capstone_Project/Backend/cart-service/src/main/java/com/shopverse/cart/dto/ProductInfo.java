package com.shopverse.cart.dto;

import java.math.BigDecimal;

public record ProductInfo(

        Long id,

        String sku,

        String name,

        String description,

        String brand,

        BigDecimal price,

        String imageUrl,

        Long categoryId,

        String categoryName,

        boolean active,

        double averageRating,

        long reviewCount

) {
}