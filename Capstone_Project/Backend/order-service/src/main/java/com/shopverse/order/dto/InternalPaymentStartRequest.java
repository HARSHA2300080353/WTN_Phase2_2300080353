package com.shopverse.order.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record InternalPaymentStartRequest(

        @NotNull @Positive Long userId,

        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal amount,

        @NotBlank @Pattern(regexp = "INR") String currency

) {
}