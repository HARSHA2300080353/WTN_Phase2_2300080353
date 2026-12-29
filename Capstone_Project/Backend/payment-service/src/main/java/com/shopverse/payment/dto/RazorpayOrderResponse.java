package com.shopverse.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RazorpayOrderResponse(

        String id,
        String entity,
        Long amount,

        @JsonProperty("amount_paid") Long amountPaid,

        @JsonProperty("amount_due") Long amountDue,

        String currency,
        String receipt,
        String status,
        Integer attempts,

        @JsonProperty("created_at") Long createdAt

) {
}