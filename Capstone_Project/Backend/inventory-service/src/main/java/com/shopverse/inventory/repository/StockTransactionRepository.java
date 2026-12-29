package com.shopverse.inventory.repository;

import com.shopverse.inventory.entity.StockTransaction;
import com.shopverse.inventory.entity.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionRepository
        extends JpaRepository<StockTransaction, Long> {

    Page<StockTransaction> findByInventory_ProductId(
            Long productId,
            Pageable pageable);

    Page<StockTransaction> findByInventory_ProductIdAndTransactionType(
            Long productId,
            TransactionType transactionType,
            Pageable pageable);

    Page<StockTransaction> findByTransactionType(
            TransactionType transactionType,
            Pageable pageable);
}