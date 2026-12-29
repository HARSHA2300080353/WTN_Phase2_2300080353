package com.shopverse.inventory.service;

import com.shopverse.inventory.client.ProductClient;
import com.shopverse.inventory.dto.*;
import com.shopverse.inventory.entity.Inventory;
import com.shopverse.inventory.entity.TransactionType;
import com.shopverse.inventory.repository.InventoryRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class InventoryService {

    private static final int MAX_STOCK = 1000000;

    private final InventoryRepository inventoryRepository;

    private final ProductClient productClient;

    private final StockTransactionService transactionService;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductClient productClient,
            StockTransactionService transactionService) {

        this.inventoryRepository = inventoryRepository;
        this.productClient = productClient;
        this.transactionService = transactionService;
    }

    public InventoryResponse createInventory(
            InventoryRequest request) {

        productClient.getProduct(request.productId());

        if (inventoryRepository.existsByProductId(
                request.productId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inventory already exists for this product");
        }

        Inventory inventory = new Inventory();

        inventory.setProductId(request.productId());
        inventory.setTotalQuantity(request.totalQuantity());
        inventory.setReservedQuantity(0);
        inventory.setLowStockThreshold(
                request.lowStockThreshold());

        Inventory saved = inventoryRepository.saveAndFlush(inventory);

        transactionService.recordTransaction(
                saved,
                TransactionType.STOCK_ADDED,
                request.totalQuantity(),
                null,
                "Initial inventory created",
                0,
                0);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(Long productId) {

        return toResponse(findInventory(productId));
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryResponse> getAllInventory(
            int page,
            int size) {

        return PageResponse.from(
                inventoryRepository
                        .findAll(createPageable(page, size))
                        .map(this::toResponse));
    }

    public InventoryResponse addStock(
            Long productId,
            StockUpdateRequest request) {

        Inventory inventory = findInventoryForUpdate(productId);

        int previousQuantity = inventory.getTotalQuantity();

        int previousReserved = inventory.getReservedQuantity();

        if ((long) previousQuantity + request.quantity() > MAX_STOCK) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum stock limit exceeded");
        }

        inventory.setTotalQuantity(
                previousQuantity + request.quantity());

        Inventory saved = inventoryRepository.saveAndFlush(inventory);

        transactionService.recordTransaction(
                saved,
                TransactionType.STOCK_ADDED,
                request.quantity(),
                null,
                request.description(),
                previousQuantity,
                previousReserved);

        return toResponse(saved);
    }

    public InventoryResponse removeStock(
            Long productId,
            StockUpdateRequest request) {

        Inventory inventory = findInventoryForUpdate(productId);

        if (request.quantity() > inventory.getAvailableQuantity()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient available stock");
        }

        int previousQuantity = inventory.getTotalQuantity();

        int previousReserved = inventory.getReservedQuantity();

        inventory.setTotalQuantity(
                previousQuantity - request.quantity());

        Inventory saved = inventoryRepository.saveAndFlush(inventory);

        transactionService.recordTransaction(
                saved,
                TransactionType.STOCK_REMOVED,
                request.quantity(),
                null,
                request.description(),
                previousQuantity,
                previousReserved);

        return toResponse(saved);
    }

    public InventoryResponse adjustStock(
            Long productId,
            StockAdjustmentRequest request) {

        Inventory inventory = findInventoryForUpdate(productId);

        if (request.newQuantity() < inventory.getReservedQuantity()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "New stock cannot be less than reserved stock");
        }

        int previousQuantity = inventory.getTotalQuantity();

        int previousReserved = inventory.getReservedQuantity();

        int difference = request.newQuantity() - previousQuantity;

        if (difference == 0) {

            return toResponse(inventory);
        }

        inventory.setTotalQuantity(request.newQuantity());

        Inventory saved = inventoryRepository.saveAndFlush(inventory);

        transactionService.recordTransaction(
                saved,
                TransactionType.STOCK_ADJUSTED,
                Math.abs(difference),
                null,
                request.description(),
                previousQuantity,
                previousReserved);

        return toResponse(saved);
    }

    public InventoryResponse updateThreshold(
            Long productId,
            ThresholdRequest request) {

        Inventory inventory = findInventoryForUpdate(productId);

        inventory.setLowStockThreshold(
                request.lowStockThreshold());

        return toResponse(
                inventoryRepository.saveAndFlush(inventory));
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(
            Long productId,
            int quantity) {

        if (quantity < 1 || quantity > MAX_STOCK) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid requested quantity");
        }

        productClient.getProduct(productId);

        int availableQuantity = inventoryRepository
                .findByProductId(productId)
                .map(Inventory::getAvailableQuantity)
                .orElse(0);

        boolean available = availableQuantity >= quantity;

        return new AvailabilityResponse(
                productId,
                quantity,
                availableQuantity,
                available,
                available
                        ? "Product is available"
                        : "Insufficient stock");
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryResponse> getLowStockProducts(
            int page,
            int size) {

        return PageResponse.from(
                inventoryRepository
                        .findLowStockProducts(
                                createPageable(page, size))
                        .map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryResponse> getOutOfStockProducts(
            int page,
            int size) {

        return PageResponse.from(
                inventoryRepository
                        .findOutOfStockProducts(
                                createPageable(page, size))
                        .map(this::toResponse));
    }

    private Inventory findInventory(Long productId) {

        return inventoryRepository
                .findByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found for this product"));
    }

    private Inventory findInventoryForUpdate(Long productId) {

        return inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found for this product"));
    }

    private Pageable createPageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "productId"));
    }

    private InventoryResponse toResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getTotalQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getLowStockThreshold(),
                inventory.isInStock(),
                inventory.isLowStock(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt());
    }
}