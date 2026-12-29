package com.shopverse.inventory.service;

import com.shopverse.inventory.dto.PageResponse;
import com.shopverse.inventory.dto.StockTransactionResponse;
import com.shopverse.inventory.entity.Inventory;
import com.shopverse.inventory.entity.StockTransaction;
import com.shopverse.inventory.entity.TransactionType;
import com.shopverse.inventory.repository.StockTransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StockTransactionService {

    private final StockTransactionRepository transactionRepository;

    public StockTransactionService(
            StockTransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void recordTransaction(
            Inventory inventory,
            TransactionType transactionType,
            int quantity,
            String referenceId,
            String description,
            int previousQuantity,
            int previousReservedQuantity) {

        StockTransaction transaction = new StockTransaction();

        transaction.setInventory(inventory);
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(quantity);
        transaction.setReferenceId(referenceId);
        transaction.setDescription(description);

        transaction.setPreviousQuantity(previousQuantity);
        transaction.setNewQuantity(
                inventory.getTotalQuantity());

        transaction.setPreviousReservedQuantity(
                previousReservedQuantity);

        transaction.setNewReservedQuantity(
                inventory.getReservedQuantity());

        transactionRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public PageResponse<StockTransactionResponse> getTransactions(
            Long productId,
            TransactionType transactionType,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"));

        Page<StockTransaction> result;

        if (productId != null && transactionType != null) {

            result = transactionRepository
                    .findByInventory_ProductIdAndTransactionType(
                            productId,
                            transactionType,
                            pageable);

        } else if (productId != null) {

            result = transactionRepository
                    .findByInventory_ProductId(
                            productId,
                            pageable);

        } else if (transactionType != null) {

            result = transactionRepository
                    .findByTransactionType(
                            transactionType,
                            pageable);

        } else {

            result = transactionRepository.findAll(pageable);
        }

        return PageResponse.from(
                result.map(this::toResponse));
    }

    private StockTransactionResponse toResponse(
            StockTransaction transaction) {

        return new StockTransactionResponse(
                transaction.getId(),
                transaction.getInventory().getProductId(),
                transaction.getTransactionType(),
                transaction.getQuantity(),
                transaction.getReferenceId(),
                transaction.getDescription(),
                transaction.getPreviousQuantity(),
                transaction.getNewQuantity(),
                transaction.getPreviousReservedQuantity(),
                transaction.getNewReservedQuantity(),
                transaction.getCreatedAt());
    }
}