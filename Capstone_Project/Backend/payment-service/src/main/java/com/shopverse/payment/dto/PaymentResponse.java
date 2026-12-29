package com.shopverse.payment.dto;

import com.shopverse.payment.entity.PaymentStatus;
import com.shopverse.payment.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(

        Long id,
        String paymentNumber,
        Long orderId,
        Long userId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        PaymentMethod paymentMethod,
        String razorpayOrderId,
        String razorpayPaymentId,
        String failureReason,
        boolean signatureVerified,
        boolean orderSynchronized,
        boolean inventoryConfirmed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime paidAt,
        LocalDateTime refundedAt

) {
}