package com.shopverse.inventory.service;

import com.shopverse.inventory.client.ProductClient;
import com.shopverse.inventory.dto.StockReservationRequest;
import com.shopverse.inventory.dto.StockReservationResponse;
import com.shopverse.inventory.entity.Inventory;
import com.shopverse.inventory.entity.ReservationStatus;
import com.shopverse.inventory.entity.StockReservation;
import com.shopverse.inventory.entity.TransactionType;
import com.shopverse.inventory.repository.InventoryRepository;
import com.shopverse.inventory.repository.StockReservationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StockReservationService {

    private final InventoryRepository inventoryRepository;

    private final StockReservationRepository reservationRepository;

    private final StockTransactionService transactionService;

    private final ProductClient productClient;

    public StockReservationService(
            InventoryRepository inventoryRepository,
            StockReservationRepository reservationRepository,
            StockTransactionService transactionService,
            ProductClient productClient) {

        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
        this.transactionService = transactionService;
        this.productClient = productClient;
    }

    public StockReservationResponse reserveStock(
            StockReservationRequest request) {

        productClient.getProduct(request.productId());

        Inventory inventory = findInventoryForUpdate(request.productId());

        Optional<StockReservation> existing = reservationRepository
                .findByInventory_ProductIdAndOrderId(
                        request.productId(),
                        request.orderId());

        if (existing.isPresent()) {

            StockReservation reservation = existing.get();

            if (reservation.getStatus() == ReservationStatus.RESERVED
                    && reservation.getQuantity() == request.quantity()) {

                return toResponse(reservation);
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reservation already exists for this order and product");
        }

        if (request.quantity() > inventory.getAvailableQuantity()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for reservation");
        }

        int previousQuantity = inventory.getTotalQuantity();

        int previousReserved = inventory.getReservedQuantity();

        inventory.setReservedQuantity(
                previousReserved + request.quantity());

        inventoryRepository.saveAndFlush(inventory);

        StockReservation reservation = new StockReservation();

        reservation.setInventory(inventory);
        reservation.setOrderId(request.orderId());
        reservation.setQuantity(request.quantity());
        reservation.setStatus(ReservationStatus.RESERVED);

        StockReservation saved = reservationRepository.saveAndFlush(reservation);

        transactionService.recordTransaction(
                inventory,
                TransactionType.STOCK_RESERVED,
                request.quantity(),
                String.valueOf(request.orderId()),
                "Stock reserved for order",
                previousQuantity,
                previousReserved);

        return toResponse(saved);
    }

    public StockReservationResponse confirmReservation(
            Long orderId,
            Long productId) {

        Inventory inventory = findInventoryForUpdate(productId);

        StockReservation reservation = findReservation(orderId, productId);

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {

            return toResponse(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only reserved stock can be confirmed");
        }

        int quantity = reservation.getQuantity();

        int previousQuantity = inventory.getTotalQuantity();

        int previousReserved = inventory.getReservedQuantity();

        if (previousReserved < quantity
                || previousQuantity < quantity) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inventory reservation mismatch");
        }

        inventory.setTotalQuantity(
                previousQuantity - quantity);

        inventory.setReservedQuantity(
                previousReserved - quantity);

        inventoryRepository.saveAndFlush(inventory);

        reservation.setStatus(
                ReservationStatus.CONFIRMED);

        StockReservation saved = reservationRepository.saveAndFlush(reservation);

        transactionService.recordTransaction(
                inventory,
                TransactionType.STOCK_CONFIRMED,
                quantity,
                String.valueOf(orderId),
                "Stock confirmed after successful payment",
                previousQuantity,
                previousReserved);

        return toResponse(saved);
    }

    public StockReservationResponse releaseReservation(
            Long orderId,
            Long productId) {

        Inventory inventory = findInventoryForUpdate(productId);

        StockReservation reservation = findReservation(orderId, productId);

        if (reservation.getStatus() == ReservationStatus.RELEASED) {

            return toResponse(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only reserved stock can be released");
        }

        int quantity = reservation.getQuantity();

        int previousQuantity = inventory.getTotalQuantity();

        int previousReserved = inventory.getReservedQuantity();

        if (previousReserved < quantity) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inventory reservation mismatch");
        }

        inventory.setReservedQuantity(
                previousReserved - quantity);

        inventoryRepository.saveAndFlush(inventory);

        reservation.setStatus(
                ReservationStatus.RELEASED);

        StockReservation saved = reservationRepository.saveAndFlush(reservation);

        transactionService.recordTransaction(
                inventory,
                TransactionType.STOCK_RELEASED,
                quantity,
                String.valueOf(orderId),
                "Reserved stock released",
                previousQuantity,
                previousReserved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StockReservationResponse getReservation(
            Long orderId,
            Long productId) {

        return toResponse(
                findReservation(orderId, productId));
    }

    @Transactional(readOnly = true)
    public List<StockReservationResponse> getOrderReservations(
            Long orderId) {

        return reservationRepository
                .findAllByOrderIdOrderByIdAsc(orderId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Inventory findInventoryForUpdate(Long productId) {

        return inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found for this product"));
    }

    private StockReservation findReservation(
            Long orderId,
            Long productId) {

        return reservationRepository
                .findByInventory_ProductIdAndOrderId(
                        productId,
                        orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stock reservation not found"));
    }

    private StockReservationResponse toResponse(
            StockReservation reservation) {

        return new StockReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getInventory().getProductId(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt());
    }
}