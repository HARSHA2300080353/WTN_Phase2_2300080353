package com.shopverse.payment.entity;

public enum PaymentStatus {

    CREATED,
    PENDING,
    AUTHORIZED,
    SUCCESS,
    FAILED,
    CANCELLED,
    REFUND_PENDING,
    REFUNDED
}