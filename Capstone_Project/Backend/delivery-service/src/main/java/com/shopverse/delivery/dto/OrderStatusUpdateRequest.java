package com.shopverse.delivery.dto;

import com.shopverse.delivery.entity.ShipmentStatus;

public record OrderStatusUpdateRequest(

        ShipmentStatus status,

        String description

) {
}