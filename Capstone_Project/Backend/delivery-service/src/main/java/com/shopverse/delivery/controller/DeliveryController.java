package com.shopverse.delivery.controller;

import com.shopverse.delivery.dto.*;
import com.shopverse.delivery.service.DeliveryService;

import jakarta.validation.constraints.Positive;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(
            DeliveryService deliveryService) {

        this.deliveryService = deliveryService;
    }

    @GetMapping("/status")
    public MessageResponse status() {

        return new MessageResponse(
                "ShopVerse Delivery Service is running");
    }

    @GetMapping("/orders/{orderId}")
    public ShipmentResponse getShipment(

            @PathVariable("orderId") @Positive Long orderId,

            @AuthenticationPrincipal AuthUser customer) {

        return deliveryService.getCustomerShipment(
                orderId,
                customer);
    }

    @GetMapping("/track/{trackingNumber}")
    public ShipmentResponse trackShipment(

            @PathVariable("trackingNumber") String trackingNumber,

            @AuthenticationPrincipal AuthUser customer) {

        return deliveryService.trackShipment(
                trackingNumber,
                customer);
    }

    @GetMapping("/orders/{orderId}/history")
    public List<TrackingHistoryResponse> getTrackingHistory(

            @PathVariable("orderId") @Positive Long orderId,

            @AuthenticationPrincipal AuthUser customer) {

        return deliveryService.getCustomerHistory(
                orderId,
                customer);
    }

    @GetMapping("/my")
    public PageResponse<ShipmentResponse> getMyShipments(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @AuthenticationPrincipal AuthUser customer) {

        return deliveryService.getCustomerShipments(
                customer,
                page,
                size);
    }
}