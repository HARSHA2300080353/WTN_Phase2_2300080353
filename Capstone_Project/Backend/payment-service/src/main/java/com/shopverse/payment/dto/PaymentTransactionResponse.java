package com.shopverse.payment.dto;

import com.shopverse.payment.entity.TransactionType;
import com.shopverse.payment.entity.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentTransactionResponse(

        Long id,
        Long paymentId,
        TransactionType transactionType,
        TransactionStatus transactionStatus,
        BigDecimal amount,
        String currency,
        String referenceId,
        String description,
        LocalDateTime createdAt

) {
}