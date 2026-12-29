package com.shopverse.delivery.dto;

import com.shopverse.delivery.entity.ShipmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ShipmentResponse(

        Long id,

        Long orderId,

        String orderNumber,

        Long userId,

        String trackingNumber,

        String courierName,

        LocalDate estimatedDeliveryDate,

        ShipmentStatus status,

        String currentLocation,

        ShipmentStatus pendingStatus,

        boolean synchronizationPending,

        LocalDateTime shippedAt,

        LocalDateTime deliveredAt,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}