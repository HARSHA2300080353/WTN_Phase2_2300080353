package com.shopverse.inventory.dto;

import jakarta.validation.constraints.*;

public record ThresholdRequest(

        @NotNull(message = "Threshold is required") @Min(value = 0, message = "Threshold cannot be negative") @Max(value = 1000000) Integer lowStockThreshold

) {
}