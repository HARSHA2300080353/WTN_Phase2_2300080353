package com.shopverse.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlaceOrderRequest(

        @NotNull(message = "Shipping address ID is required") @Positive(message = "Address ID must be positive") Long addressId

) {
}