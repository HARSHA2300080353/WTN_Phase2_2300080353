package com.shopverse.delivery.controller;

import com.shopverse.delivery.dto.*;
import com.shopverse.delivery.entity.ShipmentStatus;
import com.shopverse.delivery.service.DeliveryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery/admin")
public class AdminDeliveryController {

    private final DeliveryService deliveryService;

    public AdminDeliveryController(
            DeliveryService deliveryService) {

        this.deliveryService = deliveryService;
    }

    @PostMapping("/shipments")
    @ResponseStatus(HttpStatus.CREATED)
    public ShipmentResponse createShipment(

            @Valid @RequestBody CreateShipmentRequest request,

            @AuthenticationPrincipal AuthUser admin,

            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return deliveryService.createShipment(
                request,
                admin,
                authorization);
    }

    @PatchMapping("/orders/{orderId}/status")
    public ShipmentResponse updateShipmentStatus(

            @PathVariable("orderId") @Positive Long orderId,

            @Valid @RequestBody UpdateShipmentStatusRequest request,

            @AuthenticationPrincipal AuthUser admin,

            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return deliveryService.updateShipmentStatus(
                orderId,
                request,
                admin,
                authorization);
    }

    @PostMapping("/orders/{orderId}/retry-sync")
    public ShipmentResponse retrySynchronization(

            @PathVariable("orderId") @Positive Long orderId,

            @AuthenticationPrincipal AuthUser admin,

            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return deliveryService.retrySynchronization(
                orderId,
                admin,
                authorization);
    }

    @GetMapping("/orders/{orderId}")
    public ShipmentResponse getShipment(

            @PathVariable("orderId") @Positive Long orderId,

            @AuthenticationPrincipal AuthUser admin) {

        return deliveryService.getAdminShipment(
                orderId,
                admin);
    }

    @GetMapping("/orders/{orderId}/history")
    public List<TrackingHistoryResponse> getTrackingHistory(

            @PathVariable("orderId") @Positive Long orderId,

            @AuthenticationPrincipal AuthUser admin) {

        return deliveryService.getAdminHistory(
                orderId,
                admin);
    }

    @GetMapping
    public PageResponse<ShipmentResponse> getAllShipments(

            @RequestParam(required = false) ShipmentStatus status,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @AuthenticationPrincipal AuthUser admin) {

        return deliveryService.getAllShipments(
                status,
                page,
                size,
                admin);
    }

    @GetMapping("/pending")
    public PageResponse<ShipmentResponse> getPendingShipments(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @AuthenticationPrincipal AuthUser admin) {

        return deliveryService.getPendingShipments(
                page,
                size,
                admin);
    }
}