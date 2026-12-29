package com.shopverse.payment.service;

import com.shopverse.payment.dto.*;
import com.shopverse.payment.entity.Payment;
import com.shopverse.payment.entity.PaymentTransaction;

import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(

                payment.getId(),
                payment.getPaymentNumber(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getPaymentMethod(),
                payment.getRazorpayOrderId(),
                payment.getRazorpayPaymentId(),
                payment.getFailureReason(),
                payment.isSignatureVerified(),
                payment.isOrderSynchronized(),
                payment.isInventoryConfirmed(),
                payment.getCreatedAt(),
                payment.getUpdatedAt(),
                payment.getPaidAt(),
                payment.getRefundedAt());
    }

    public PaymentCheckoutResponse toCheckoutResponse(
            Payment payment,
            OrderInfo order,
            String razorpayKeyId) {

        return new PaymentCheckoutResponse(

                payment.getId(),
                payment.getPaymentNumber(),
                payment.getOrderId(),
                order.orderNumber(),
                payment.getRazorpayOrderId(),
                razorpayKeyId,
                payment.getAmount(),

                payment.getAmount()
                        .movePointRight(2)
                        .longValueExact(),

                payment.getCurrency(),
                order.customerName(),
                order.customerEmail(),
                payment.getStatus());
    }

    public PaymentTransactionResponse toTransactionResponse(
            PaymentTransaction transaction) {

        return new PaymentTransactionResponse(

                transaction.getId(),
                transaction.getPayment().getId(),
                transaction.getTransactionType(),
                transaction.getTransactionStatus(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getReferenceId(),
                transaction.getDescription(),
                transaction.getCreatedAt());
    }
}