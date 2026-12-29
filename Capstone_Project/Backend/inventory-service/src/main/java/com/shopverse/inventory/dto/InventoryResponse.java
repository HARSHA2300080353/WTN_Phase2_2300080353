package com.shopverse.inventory.dto;

import java.time.LocalDateTime;

public record InventoryResponse(

        Long id,

        Long productId,

        int totalQuantity,

        int reservedQuantity,

        int availableQuantity,

        int lowStockThreshold,

        boolean inStock,

        boolean lowStock,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}