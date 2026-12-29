package com.shopverse.inventory.dto;

import jakarta.validation.constraints.*;

public record StockUpdateRequest(

        @NotNull(message = "Quantity is required") @Min(value = 1, message = "Quantity must be at least 1") @Max(value = 1000000) Integer quantity,

        @Size(max = 1000) String description

) {
}