package com.shopverse.inventory.dto;

import jakarta.validation.constraints.*;

public record InventoryRequest(

        @NotNull(message = "Product ID is required") @Positive(message = "Product ID must be positive") Long productId,

        @NotNull(message = "Initial quantity is required") @Min(value = 0, message = "Quantity cannot be negative") @Max(value = 1000000) Integer totalQuantity,

        @NotNull(message = "Low stock threshold is required") @Min(value = 0, message = "Threshold cannot be negative") @Max(value = 1000000) Integer lowStockThreshold

) {
}