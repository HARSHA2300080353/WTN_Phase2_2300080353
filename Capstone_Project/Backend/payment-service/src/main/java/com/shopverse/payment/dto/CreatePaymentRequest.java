package com.shopverse.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePaymentRequest(

        @NotNull(message = "Order ID is required") @Positive(message = "Order ID must be positive") Long orderId

) {
}