package com.shopverse.cart.dto;

import jakarta.validation.constraints.*;

public record AddWishlistItemRequest(

        @NotNull(message = "Product ID is required") @Positive(message = "Product ID must be positive") Long productId

) {
}