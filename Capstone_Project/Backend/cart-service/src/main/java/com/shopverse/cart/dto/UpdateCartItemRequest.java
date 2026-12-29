package com.shopverse.cart.dto;

import jakarta.validation.constraints.*;

public record UpdateCartItemRequest(

        @NotNull(message = "Quantity is required") @Min(value = 1, message = "Minimum quantity is 1") @Max(value = 100, message = "Maximum quantity is 100") Integer quantity

) {
}