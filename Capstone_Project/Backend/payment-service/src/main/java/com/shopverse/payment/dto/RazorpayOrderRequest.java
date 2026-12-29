package com.shopverse.payment.dto;

public record RazorpayOrderRequest(

        long amount,
        String currency,
        String receipt

) {
}