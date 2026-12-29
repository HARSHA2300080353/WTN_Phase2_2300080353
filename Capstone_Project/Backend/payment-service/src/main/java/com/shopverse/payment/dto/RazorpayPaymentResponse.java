package com.shopverse.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RazorpayPaymentResponse(

        String id,
        String entity,
        Long amount,
        String currency,
        String status,

        @JsonProperty("order_id") String orderId,

        String method,
        Boolean captured,

        @JsonProperty("error_code") String errorCode,

        @JsonProperty("error_description") String errorDescription,

        @JsonProperty("created_at") Long createdAt

) {
}