package com.shopverse.payment.dto;

import jakarta.validation.constraints.*;

public record VerifyPaymentRequest(

        @NotNull(message = "Order ID is required") @Positive Long orderId,

        @NotBlank(message = "Razorpay order ID is required") @Size(max = 100) @Pattern(regexp = "order_[A-Za-z0-9]+") String razorpayOrderId,

        @NotBlank(message = "Razorpay payment ID is required") @Size(max = 100) @Pattern(regexp = "pay_[A-Za-z0-9]+") String razorpayPaymentId,

        @NotBlank(message = "Payment signature is required") @Pattern(regexp = "[a-fA-F0-9]{64}", message = "Invalid payment signature format") String razorpaySignature

) {
}