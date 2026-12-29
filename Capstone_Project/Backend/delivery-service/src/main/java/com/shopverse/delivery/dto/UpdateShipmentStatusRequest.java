package com.shopverse.delivery.dto;

import com.shopverse.delivery.entity.ShipmentStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateShipmentStatusRequest(

        @NotNull(message = "Shipment status is required") ShipmentStatus status,

        @NotBlank(message = "Location is required") @Size(max = 150) String location,

        @Size(max = 500) String description

) {
}