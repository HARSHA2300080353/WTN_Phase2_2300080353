package com.shopverse.cart.dto;

public record AvailabilityResponse(

        Long productId,

        int requestedQuantity,

        int availableQuantity,

        boolean available,

        String message

) {
}