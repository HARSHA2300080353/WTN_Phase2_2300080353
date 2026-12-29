package com.shopverse.delivery.service;

import com.shopverse.delivery.dto.ShipmentResponse;
import com.shopverse.delivery.dto.TrackingHistoryResponse;
import com.shopverse.delivery.entity.Shipment;
import com.shopverse.delivery.entity.TrackingHistory;

public final class ShipmentMapper {

    private ShipmentMapper() {
    }

    public static ShipmentResponse toShipmentResponse(
            Shipment shipment) {

        return new ShipmentResponse(

                shipment.getId(),

                shipment.getOrderId(),

                shipment.getOrderNumber(),

                shipment.getUserId(),

                shipment.getTrackingNumber(),

                shipment.getCourierName(),

                shipment.getEstimatedDeliveryDate(),

                shipment.getStatus(),

                shipment.getCurrentLocation(),

                shipment.getPendingStatus(),

                shipment.getPendingStatus() != null,

                shipment.getShippedAt(),

                shipment.getDeliveredAt(),

                shipment.getCreatedAt(),

                shipment.getUpdatedAt());
    }

    public static TrackingHistoryResponse toHistoryResponse(
            TrackingHistory history) {

        return new TrackingHistoryResponse(

                history.getId(),

                history.getShipment().getId(),

                history.getPreviousStatus(),

                history.getStatus(),

                history.getLocation(),

                history.getDescription(),

                history.getCreatedAt());
    }
}