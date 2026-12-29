package com.shopverse.inventory.service;

import com.shopverse.inventory.client.ProductClient;
import com.shopverse.inventory.dto.*;
import com.shopverse.inventory.entity.Inventory;
import com.shopverse.inventory.repository.InventoryRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceUnitTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private StockTransactionService transactionService;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory createInventory(
            int total,
            int reserved) {

        Inventory inventory = new Inventory();

        inventory.setProductId(1L);
        inventory.setTotalQuantity(total);
        inventory.setReservedQuantity(reserved);
        inventory.setLowStockThreshold(5);

        return inventory;
    }

    @Test
    void rejectDuplicateInventory() {

        InventoryRequest request = mock(InventoryRequest.class);

        when(request.productId()).thenReturn(1L);

        when(inventoryRepository.existsByProductId(1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.createInventory(request));

        assertEquals(409, exception.getStatusCode().value());

        verify(inventoryRepository, never())
                .saveAndFlush(any(Inventory.class));
    }

    @Test
    void checkAvailableStockSuccessfully() {

        Inventory inventory = createInventory(50, 5);

        when(inventoryRepository.findByProductId(1L))
                .thenReturn(Optional.of(inventory));

        AvailabilityResponse expected = new AvailabilityResponse(
                1L, 3, 45, true,
                "Product is available");

        assertEquals(
                expected,
                inventoryService.checkAvailability(1L, 3));
    }

    @Test
    void rejectInsufficientStock() {

        Inventory inventory = createInventory(5, 3);

        when(inventoryRepository.findByProductId(1L))
                .thenReturn(Optional.of(inventory));

        AvailabilityResponse expected = new AvailabilityResponse(
                1L, 4, 2, false,
                "Insufficient stock");

        assertEquals(
                expected,
                inventoryService.checkAvailability(1L, 4));
    }

    @Test
    void rejectInvalidRequestedQuantity() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.checkAvailability(1L, 0));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(inventoryRepository, productClient);
    }

    @Test
    void addStockSuccessfully() {

        Inventory inventory = createInventory(50, 5);

        StockUpdateRequest request = mock(StockUpdateRequest.class);

        when(request.quantity()).thenReturn(20);

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.saveAndFlush(inventory))
                .thenReturn(inventory);

        assertNotNull(inventoryService.addStock(1L, request));

        assertEquals(70, inventory.getTotalQuantity());
        assertEquals(65, inventory.getAvailableQuantity());

        verify(inventoryRepository).saveAndFlush(inventory);
    }

    @Test
    void removeAvailableStockSuccessfully() {

        Inventory inventory = createInventory(50, 10);

        StockUpdateRequest request = mock(StockUpdateRequest.class);

        when(request.quantity()).thenReturn(5);

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.saveAndFlush(inventory))
                .thenReturn(inventory);

        inventoryService.removeStock(1L, request);

        assertEquals(45, inventory.getTotalQuantity());
        assertEquals(35, inventory.getAvailableQuantity());
    }

    @Test
    void preventRemovingReservedStock() {

        Inventory inventory = createInventory(10, 8);

        StockUpdateRequest request = mock(StockUpdateRequest.class);

        when(request.quantity()).thenReturn(5);

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.removeStock(1L, request));

        assertEquals(409, exception.getStatusCode().value());
        assertEquals(10, inventory.getTotalQuantity());

        verify(inventoryRepository, never())
                .saveAndFlush(any(Inventory.class));
    }

    @Test
    void preventAdjustmentBelowReservedQuantity() {

        Inventory inventory = createInventory(20, 10);

        StockAdjustmentRequest request = mock(StockAdjustmentRequest.class);

        when(request.newQuantity()).thenReturn(5);

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.adjustStock(1L, request));

        assertEquals(409, exception.getStatusCode().value());

        assertEquals(20, inventory.getTotalQuantity());
        assertEquals(10, inventory.getReservedQuantity());
    }

    @Test
    void rejectMissingInventory() {

        when(inventoryRepository.findByProductId(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.getInventory(99L));

        assertEquals(404, exception.getStatusCode().value());
    }
}