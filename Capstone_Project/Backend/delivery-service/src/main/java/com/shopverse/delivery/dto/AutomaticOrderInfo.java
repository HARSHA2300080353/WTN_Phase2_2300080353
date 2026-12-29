package com.shopverse.delivery.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AutomaticOrderInfo(

        Long id,

        String orderNumber,

        Long userId,

        String status,

        String paymentStatus,

        Boolean inventoryConfirmed,

        LocalDateTime confirmedAt

) {

    public OrderInfo toOrderInfo() {

        return new OrderInfo(

                id,

                orderNumber,

                userId,

                status,

                paymentStatus,

                inventoryConfirmed);
    }
}