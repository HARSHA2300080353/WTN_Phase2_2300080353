package com.shopverse.payment.dto;

import com.shopverse.payment.entity.PaymentStatus;

import java.math.BigDecimal;

public record PaymentCheckoutResponse(

        Long paymentId,
        String paymentNumber,
        Long orderId,
        String orderNumber,
        String razorpayOrderId,
        String razorpayKeyId,
        BigDecimal amount,
        long amountInPaise,
        String currency,
        String customerName,
        String customerEmail,
        PaymentStatus status

) {
}