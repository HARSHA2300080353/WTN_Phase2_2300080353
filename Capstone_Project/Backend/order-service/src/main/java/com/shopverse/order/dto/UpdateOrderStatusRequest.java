package com.shopverse.order.dto;

import com.shopverse.order.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateOrderStatusRequest(

        @NotNull(message = "Order status is required") OrderStatus status,

        @Size(max = 1000) String description

) {
}