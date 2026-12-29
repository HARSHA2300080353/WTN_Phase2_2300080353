package com.shopverse.inventory.controller;

import com.shopverse.inventory.dto.PageResponse;
import com.shopverse.inventory.dto.StockTransactionResponse;
import com.shopverse.inventory.entity.TransactionType;
import com.shopverse.inventory.service.StockTransactionService;

import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory/admin/transactions")
public class StockTransactionController {

    private final StockTransactionService transactionService;

    public StockTransactionController(
            StockTransactionService transactionService) {

        this.transactionService = transactionService;
    }

    @GetMapping
    public PageResponse<StockTransactionResponse> getTransactions(

            @RequestParam(required = false) @Positive Long productId,

            @RequestParam(required = false) TransactionType transactionType,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        return transactionService.getTransactions(
                productId,
                transactionType,
                page,
                size);
    }
}