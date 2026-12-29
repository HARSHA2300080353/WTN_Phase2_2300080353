package com.shopverse.inventory.dto;

import jakarta.validation.constraints.*;

public record StockAdjustmentRequest(

        @NotNull(message = "New quantity is required") @Min(value = 0, message = "Quantity cannot be negative") @Max(value = 1000000) Integer newQuantity,

        @NotBlank(message = "Adjustment reason is required") @Size(max = 1000) String description

) {
}