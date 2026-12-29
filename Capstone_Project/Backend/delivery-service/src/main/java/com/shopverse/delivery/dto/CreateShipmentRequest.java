package com.shopverse.delivery.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateShipmentRequest(

        @NotNull(message = "Order ID is required") @Positive(message = "Order ID must be positive") Long orderId,

        @NotBlank(message = "Courier name is required") @Size(max = 100) String courierName,

        @NotNull(message = "Estimated delivery date is required") @FutureOrPresent(message = "Delivery date cannot be in the past") LocalDate estimatedDeliveryDate,

        @NotBlank(message = "Location is required") @Size(max = 150) String location

) {
}