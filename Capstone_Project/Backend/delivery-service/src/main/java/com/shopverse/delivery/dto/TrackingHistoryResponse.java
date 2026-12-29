package com.shopverse.delivery.dto;

import com.shopverse.delivery.entity.ShipmentStatus;

import java.time.LocalDateTime;

public record TrackingHistoryResponse(

        Long id,

        Long shipmentId,

        ShipmentStatus previousStatus,

        ShipmentStatus status,

        String location,

        String description,

        LocalDateTime createdAt

) {
}