package com.shopverse.payment.dto;

import java.math.BigDecimal;

public record OrderSyncResponse(

        Long id,
        String orderNumber,
        Long userId,
        BigDecimal totalAmount,
        String currency,
        String status,
        String paymentStatus,
        String paymentReference,
        boolean inventoryReserved,
        boolean inventoryConfirmed

) {
}