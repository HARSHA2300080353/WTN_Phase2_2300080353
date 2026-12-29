package com.shopverse.payment.dto;

import jakarta.validation.constraints.*;

public record PaymentFailureRequest(

        @NotNull(message = "Order ID is required") @Positive Long orderId,

        @NotBlank(message = "Failure reason is required") @Size(max = 1000) String reason

) {
}