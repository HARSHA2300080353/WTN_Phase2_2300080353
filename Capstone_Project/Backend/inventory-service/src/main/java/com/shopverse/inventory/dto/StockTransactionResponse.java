package com.shopverse.inventory.dto;

import com.shopverse.inventory.entity.TransactionType;

import java.time.LocalDateTime;

public record StockTransactionResponse(

        Long id,

        Long productId,

        TransactionType transactionType,

        int quantity,

        String referenceId,

        String description,

        int previousQuantity,

        int newQuantity,

        int previousReservedQuantity,

        int newReservedQuantity,

        LocalDateTime createdAt

) {
}