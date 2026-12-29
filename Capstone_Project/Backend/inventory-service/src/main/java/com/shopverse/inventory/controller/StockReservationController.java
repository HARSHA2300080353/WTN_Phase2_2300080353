package com.shopverse.inventory.controller;

import com.shopverse.inventory.dto.StockReservationRequest;
import com.shopverse.inventory.dto.StockReservationResponse;
import com.shopverse.inventory.service.StockReservationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory/reservations")
public class StockReservationController {

    private final StockReservationService reservationService;

    public StockReservationController(
            StockReservationService reservationService) {

        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<StockReservationResponse> reserveStock(

            @Valid @RequestBody StockReservationRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservationService.reserveStock(request));
    }

    @PatchMapping("/{orderId}/product/{productId}/confirm")
    public StockReservationResponse confirmReservation(

            @PathVariable @Positive Long orderId,

            @PathVariable @Positive Long productId) {

        return reservationService.confirmReservation(
                orderId, productId);
    }

    @PatchMapping("/{orderId}/product/{productId}/release")
    public StockReservationResponse releaseReservation(

            @PathVariable @Positive Long orderId,

            @PathVariable @Positive Long productId) {

        return reservationService.releaseReservation(
                orderId, productId);
    }

    @GetMapping("/{orderId}/product/{productId}")
    public StockReservationResponse getReservation(

            @PathVariable @Positive Long orderId,

            @PathVariable @Positive Long productId) {

        return reservationService.getReservation(
                orderId, productId);
    }

    @GetMapping("/{orderId}")
    public List<StockReservationResponse> getOrderReservations(

            @PathVariable @Positive Long orderId) {

        return reservationService.getOrderReservations(orderId);
    }
}