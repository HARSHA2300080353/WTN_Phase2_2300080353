package com.shopverse.inventory.controller;

import com.shopverse.inventory.dto.*;
import com.shopverse.inventory.service.InventoryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(
            InventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    @GetMapping("/status")
    public Map<String, String> getStatus() {

        return Map.of(
                "service", "inventory-service",
                "status", "UP",
                "message", "Inventory Service is running");
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(
            @Valid @RequestBody InventoryRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(inventoryService.createInventory(request));
    }

    @GetMapping
    public PageResponse<InventoryResponse> getAllInventory(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        return inventoryService.getAllInventory(page, size);
    }

    @GetMapping("/product/{productId}")
    public InventoryResponse getInventory(

            @PathVariable @Positive Long productId) {

        return inventoryService.getInventory(productId);
    }

    @PatchMapping("/product/{productId}/add")
    public InventoryResponse addStock(

            @PathVariable @Positive Long productId,

            @Valid @RequestBody StockUpdateRequest request) {

        return inventoryService.addStock(productId, request);
    }

    @PatchMapping("/product/{productId}/remove")
    public InventoryResponse removeStock(

            @PathVariable @Positive Long productId,

            @Valid @RequestBody StockUpdateRequest request) {

        return inventoryService.removeStock(productId, request);
    }

    @PutMapping("/product/{productId}/adjust")
    public InventoryResponse adjustStock(

            @PathVariable @Positive Long productId,

            @Valid @RequestBody StockAdjustmentRequest request) {

        return inventoryService.adjustStock(productId, request);
    }

    @PatchMapping("/product/{productId}/threshold")
    public InventoryResponse updateThreshold(

            @PathVariable @Positive Long productId,

            @Valid @RequestBody ThresholdRequest request) {

        return inventoryService.updateThreshold(
                productId, request);
    }

    @GetMapping("/product/{productId}/availability")
    public AvailabilityResponse checkAvailability(

            @PathVariable @Positive Long productId,

            @RequestParam(defaultValue = "1") int quantity) {

        return inventoryService.checkAvailability(
                productId, quantity);
    }

    @GetMapping("/admin/low-stock")
    public PageResponse<InventoryResponse> getLowStockProducts(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        return inventoryService.getLowStockProducts(
                page, size);
    }

    @GetMapping("/admin/out-of-stock")
    public PageResponse<InventoryResponse> getOutOfStockProducts(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        return inventoryService.getOutOfStockProducts(
                page, size);
    }
}