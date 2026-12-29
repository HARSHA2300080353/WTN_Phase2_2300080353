package com.shopverse.inventory.dto;

import com.shopverse.inventory.entity.ReservationStatus;

import java.time.LocalDateTime;

public record StockReservationResponse(

        Long id,

        Long orderId,

        Long productId,

        int quantity,

        ReservationStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}