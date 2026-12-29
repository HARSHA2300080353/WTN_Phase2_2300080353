package com.shopverse.order.dto;

import com.shopverse.order.entity.PaymentStatus;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PaymentUpdateRequest(

        @NotNull PaymentStatus paymentStatus,

        @NotBlank @Size(max = 150) String paymentReference,

        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal amount,

        @NotBlank @Pattern(regexp = "INR") String currency

) {
}