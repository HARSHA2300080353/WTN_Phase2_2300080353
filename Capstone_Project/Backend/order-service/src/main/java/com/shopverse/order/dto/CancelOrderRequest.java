package com.shopverse.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelOrderRequest(

        @NotBlank(message = "Cancellation reason is required") @Size(max = 1000) String reason

) {
}