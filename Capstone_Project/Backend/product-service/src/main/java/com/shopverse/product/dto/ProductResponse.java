package com.shopverse.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(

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
        long reviewCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}