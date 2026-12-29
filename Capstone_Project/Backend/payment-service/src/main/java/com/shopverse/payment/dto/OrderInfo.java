package com.shopverse.payment.dto;

import java.math.BigDecimal;

public record OrderInfo(

        Long id,
        String orderNumber,
        Long userId,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        String currency,
        String status,
        String paymentStatus,
        String paymentReference,
        boolean inventoryReserved,
        boolean inventoryConfirmed

) {
}