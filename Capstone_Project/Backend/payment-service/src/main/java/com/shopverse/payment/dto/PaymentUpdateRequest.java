package com.shopverse.payment.dto;

import java.math.BigDecimal;

public record PaymentUpdateRequest(

        String paymentStatus,
        String paymentReference,
        BigDecimal amount,
        String currency

) {
}