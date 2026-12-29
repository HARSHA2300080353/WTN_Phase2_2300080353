package com.shopverse.order.controller;

import com.shopverse.order.dto.DeliveryOrderResponse;
import com.shopverse.order.dto.UpdateOrderStatusRequest;
import com.shopverse.order.entity.Order;
import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.entity.PaymentStatus;
import com.shopverse.order.repository.OrderRepository;
import com.shopverse.order.service.OrderPersistenceService;

import jakarta.validation.Valid;

import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/internal/delivery/orders")
public class InternalDeliveryController {

    private final OrderRepository orderRepository;

    private final OrderPersistenceService persistenceService;

    public InternalDeliveryController(
            OrderRepository orderRepository,
            OrderPersistenceService persistenceService) {

        this.orderRepository = orderRepository;

        this.persistenceService = persistenceService;
    }

    @GetMapping("/eligible")
    public List<DeliveryOrderResponse> getEligibleOrders(

            @RequestParam(name = "afterId", defaultValue = "0") Long afterId,

            @RequestParam(name = "size", defaultValue = "50") int size,

            @RequestParam(name = "confirmedFrom") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime confirmedFrom) {

        if (afterId < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        return orderRepository.findEligibleDeliveryOrders(

                afterId,

                OrderStatus.CONFIRMED,

                PaymentStatus.PAID,

                confirmedFrom,

                PageRequest.of(0, size))

                .stream()

                .map(DeliveryOrderResponse::from)

                .toList();
    }

    @GetMapping("/{orderId}")
    public DeliveryOrderResponse getOrder(

            @PathVariable("orderId") Long orderId) {

        Order order = orderRepository.findById(orderId)

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        if (order.getPaymentStatus() != PaymentStatus.PAID
                || !order.isInventoryConfirmed()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment and inventory confirmation required");
        }

        return DeliveryOrderResponse.from(order);
    }

    @PatchMapping("/{orderId}/status")
    public DeliveryOrderResponse updateStatus(

            @PathVariable("orderId") Long orderId,

            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return DeliveryOrderResponse.from(

                persistenceService.updateAutomaticStatus(
                        orderId,
                        request));
    }
}