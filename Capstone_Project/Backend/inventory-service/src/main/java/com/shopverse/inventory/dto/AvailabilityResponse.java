package com.shopverse.inventory.dto;

public record AvailabilityResponse(

        Long productId,

        int requestedQuantity,

        int availableQuantity,

        boolean available,

        String message

) {
}