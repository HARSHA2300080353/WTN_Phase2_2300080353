package com.shopverse.order.dto;

public record StockReservationRequest(
        Long orderId,
        Long productId,
        int quantity) {
}