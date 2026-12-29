package com.shopverse.delivery.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderInfo(

        Long id,

        String orderNumber,

        Long userId,

        String status,

        String paymentStatus,

        Boolean inventoryConfirmed

) {
}