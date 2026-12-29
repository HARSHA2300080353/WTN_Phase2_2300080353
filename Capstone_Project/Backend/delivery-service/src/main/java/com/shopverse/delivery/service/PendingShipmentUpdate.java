package com.shopverse.delivery.service;

import com.shopverse.delivery.entity.ShipmentStatus;

public record PendingShipmentUpdate(

        Long orderId,

        String orderNumber,

        Long userId,

        ShipmentStatus previousStatus,

        ShipmentStatus targetStatus,

        String location,

        String description,

        Long changedBy

) {
}