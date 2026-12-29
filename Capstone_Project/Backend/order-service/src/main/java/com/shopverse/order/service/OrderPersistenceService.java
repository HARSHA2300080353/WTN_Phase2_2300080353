package com.shopverse.order.service;

import com.shopverse.order.dto.*;
import com.shopverse.order.entity.*;
import com.shopverse.order.repository.*;

import org.springframework.http.HttpStatus;
import com.shopverse.order.service.NotificationPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Service
@Transactional
public class OrderPersistenceService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final OrderAddressRepository addressRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final OrderMapper mapper;
    private final NotificationPublisher notificationPublisher;

    public OrderPersistenceService(
            OrderRepository orderRepository,
            OrderItemRepository itemRepository,
            OrderAddressRepository addressRepository,
            OrderStatusHistoryRepository historyRepository,
            OrderMapper mapper,
            NotificationPublisher notificationPublisher) {

        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.addressRepository = addressRepository;
        this.historyRepository = historyRepository;
        this.mapper = mapper;
        this.notificationPublisher = notificationPublisher;
    }

    public OrderResponse createOrder(
            AuthUser user,
            CartInfo cart,
            AddressInfo address) {

        BigDecimal subtotal = cart.items().stream()
                .map(item -> item.unitPrice().multiply(
                        BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shippingCharge = subtotal.compareTo(new BigDecimal("500")) >= 0
                ? BigDecimal.ZERO
                : new BigDecimal("49.00");

        Order order = new Order();

        order.setOrderNumber(
                "SV-" + UUID.randomUUID()
                        .toString().toUpperCase());

        order.setUserId(user.id());
        order.setCustomerName(user.name());
        order.setCustomerEmail(user.email());
        order.setSubtotal(subtotal);
        order.setShippingCharge(shippingCharge);
        order.setTotalAmount(subtotal.add(shippingCharge));
        order.setCurrency("INR");
        order.setStatus(OrderStatus.RESERVING);
        order.setPaymentStatus(PaymentStatus.PENDING);

        orderRepository.saveAndFlush(order);

        for (CartItemInfo cartItem : cart.items()) {

            OrderItem item = new OrderItem();

            item.setOrder(order);
            item.setProductId(cartItem.productId());
            item.setSku(cartItem.sku());
            item.setProductName(cartItem.productName());
            item.setBrand(cartItem.brand());
            item.setImageUrl(cartItem.imageUrl());
            item.setQuantity(cartItem.quantity());
            item.setUnitPrice(cartItem.unitPrice());

            item.setSubtotal(
                    cartItem.unitPrice().multiply(
                            BigDecimal.valueOf(
                                    cartItem.quantity())));

            itemRepository.save(item);
        }

        OrderAddress shippingAddress = new OrderAddress();

        shippingAddress.setOrder(order);
        shippingAddress.setSourceAddressId(address.id());
        shippingAddress.setFullName(address.fullName());
        shippingAddress.setPhone(address.phone());
        shippingAddress.setAddressLine(address.addressLine());
        shippingAddress.setCity(address.city());
        shippingAddress.setState(address.state());
        shippingAddress.setPostalCode(address.postalCode());
        shippingAddress.setCountry(address.country());
        shippingAddress.setAddressType(address.addressType());

        addressRepository.save(shippingAddress);

        recordHistory(
                order,
                null,
                OrderStatus.RESERVING,
                "Order created. Reserving inventory",
                "CUSTOMER");

        return mapper.toResponse(order);
    }

    public OrderResponse markReserved(Long orderId) {

        Order order = findLocked(orderId);

        if (order.getStatus() != OrderStatus.RESERVING) {
            throw conflict("Invalid reservation state");
        }

        order.setInventoryReserved(true);

        changeStatus(
                order,
                OrderStatus.PENDING_PAYMENT,
                "Inventory reserved. Awaiting payment",
                "SYSTEM");

        return mapper.toResponse(order);
    }

    public void markReservationFailure(
            Long orderId,
            boolean cleanupSuccessful) {

        Order order = findLocked(orderId);

        if (order.getStatus() != OrderStatus.RESERVING) {
            return;
        }

        order.setInventoryReserved(!cleanupSuccessful);

        changeStatus(
                order,
                cleanupSuccessful
                        ? OrderStatus.RESERVATION_FAILED
                        : OrderStatus.RELEASE_PENDING,
                cleanupSuccessful
                        ? "Reservation failed. Stock released"
                        : "Inventory cleanup requires retry",
                "SYSTEM");
    }

    public OrderResponse beginCancellation(
            Long orderId,
            Long userId,
            String reason) {

        Order order = orderRepository
                .findByIdAndUserIdForUpdate(orderId, userId)
                .orElseThrow(() -> notFound());

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return mapper.toResponse(order);
        }

        if (order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw conflict(
                    "Paid orders require refund processing");
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT
                && order.getStatus() != OrderStatus.RELEASE_PENDING) {

            throw conflict(
                    "Order cannot be cancelled in current status");
        }

        order.setCancellationReason(reason);

        if (order.getStatus() != OrderStatus.RELEASE_PENDING) {

            changeStatus(
                    order,
                    OrderStatus.RELEASE_PENDING,
                    "Cancellation requested. Releasing inventory",
                    "CUSTOMER");
        }

        return mapper.toResponse(order);
    }

    public OrderResponse finishCancellation(Long orderId) {

        Order order = findLocked(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return mapper.toResponse(order);
        }

        if (order.getStatus() != OrderStatus.RELEASE_PENDING) {
            throw conflict("Invalid cancellation state");
        }

        order.setInventoryReserved(false);
        order.setCancelledAt(LocalDateTime.now());

        changeStatus(
                order,
                OrderStatus.CANCELLED,
                "Order cancelled and inventory released",
                "SYSTEM");

        return mapper.toResponse(order);
    }

    public OrderResponse updateStatus(
            Long orderId,
            UpdateOrderStatusRequest request) {

        return applyDeliveryStatus(
                orderId,
                request,
                "ADMIN");
    }

    public OrderResponse updateAutomaticStatus(
            Long orderId,
            UpdateOrderStatusRequest request) {

        return applyDeliveryStatus(
                orderId,
                request,
                "SYSTEM");
    }

    private OrderResponse applyDeliveryStatus(
            Long orderId,
            UpdateOrderStatusRequest request,
            String changedBy) {

        Order order = findLocked(orderId);

        if (order.getPaymentStatus() != PaymentStatus.PAID
                || !order.isInventoryConfirmed()) {

            throw conflict(
                    "Payment and inventory confirmation required");
        }

        OrderStatus current = order.getStatus();
        OrderStatus next = request.status();

        boolean valid = switch (current) {

            case CONFIRMED ->
                next == OrderStatus.PROCESSING;

            case PROCESSING ->
                next == OrderStatus.SHIPPED;

            case SHIPPED ->
                next == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                next == OrderStatus.DELIVERED;

            default -> false;
        };

        if (!valid) {

            throw conflict("Invalid order status transition");
        }

        String description = request.description();

        if (description == null || description.isBlank()) {

            description = "Order status updated to " + next;
        }

        changeStatus(
                order,
                next,
                description,
                changedBy);

        return mapper.toResponse(order);
    }

    public OrderResponse beginPayment(
            Long orderId,
            InternalPaymentStartRequest request) {

        Order order = findLocked(orderId);

        if (!order.getUserId().equals(request.userId())) {
            throw notFound();
        }

        validatePaymentAmount(
                order,
                request.amount(),
                request.currency());

        if (order.getPaymentStatus() != PaymentStatus.PENDING
                || !order.isInventoryReserved()
                || order.isInventoryConfirmed()) {

            throw conflict(
                    "Order is not eligible for payment");
        }

        if (order.getStatus() == OrderStatus.PAYMENT_IN_PROGRESS) {

            return mapper.toResponse(order);
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {

            throw conflict(
                    "Payment cannot be initiated in current state");
        }

        changeStatus(
                order,
                OrderStatus.PAYMENT_IN_PROGRESS,
                "Payment initiated",
                "PAYMENT_SERVICE");

        return mapper.toResponse(order);
    }

    public OrderResponse markPaymentCaptured(
            Long orderId,
            PaymentUpdateRequest request) {

        Order order = findLocked(orderId);

        validatePaymentAmount(
                order,
                request.amount(),
                request.currency());

        if (!"PAID".equals(
                String.valueOf(request.paymentStatus()))) {

            throw conflict(
                    "Only captured payments can be confirmed");
        }

        if (request.paymentReference() == null
                || !request.paymentReference().startsWith("pay_")) {

            throw conflict("Invalid payment reference");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {

            if (!request.paymentReference()
                    .equals(order.getPaymentReference())) {

                throw conflict(
                        "Order already has a different payment");
            }

            if (order.isInventoryConfirmed()
                    || order.getStatus() == OrderStatus.PAYMENT_CONFIRMING) {

                return mapper.toResponse(order);
            }

            throw conflict(
                    "Invalid payment synchronization state");
        }

        if (order.getStatus() != OrderStatus.PAYMENT_IN_PROGRESS
                || order.getPaymentStatus() != PaymentStatus.PENDING
                || !order.isInventoryReserved()) {

            throw conflict(
                    "Order is not ready for payment confirmation");
        }

        order.setPaymentStatus(PaymentStatus.PAID);

        order.setPaymentReference(
                request.paymentReference());

        changeStatus(
                order,
                OrderStatus.PAYMENT_CONFIRMING,
                "Payment captured. Confirming inventory",
                "PAYMENT_SERVICE");

        return mapper.toResponse(order);
    }

    public List<Long> getPaymentProductIds(Long orderId) {

        return itemRepository.findPaymentProductIds(orderId);
    }

    public OrderResponse finishPaymentConfirmation(
            Long orderId,
            String paymentReference) {

        Order order = findLocked(orderId);

        if (order.getPaymentStatus() != PaymentStatus.PAID
                || !paymentReference.equals(
                        order.getPaymentReference())) {

            throw conflict("Invalid payment confirmation");
        }

        if (order.isInventoryConfirmed()) {
            return mapper.toResponse(order);
        }

        if (order.getStatus() != OrderStatus.PAYMENT_CONFIRMING
                || !order.isInventoryReserved()) {

            throw conflict(
                    "Order is not awaiting inventory confirmation");
        }

        order.setInventoryReserved(false);
        order.setInventoryConfirmed(true);
        order.setConfirmedAt(LocalDateTime.now());

        changeStatus(
                order,
                OrderStatus.CONFIRMED,
                "Payment successful and inventory confirmed",
                "SYSTEM");

        return mapper.toResponse(order);
    }

    private void validatePaymentAmount(
            Order order,
            BigDecimal amount,
            String currency) {

        if (amount == null
                || order.getTotalAmount().compareTo(amount) != 0) {

            throw conflict("Payment amount mismatch");
        }

        if (currency == null
                || !order.getCurrency().equals(currency)) {

            throw conflict("Payment currency mismatch");
        }
    }

    private void changeStatus(
            Order order,
            OrderStatus next,
            String description,
            String changedBy) {

        OrderStatus previous = order.getStatus();

        order.setStatus(next);

        orderRepository.saveAndFlush(order);

        recordHistory(
                order,
                previous,
                next,
                description,
                changedBy);

        publishOrderNotification(order, next);
    }

    private void publishOrderNotification(
            Order order,
            OrderStatus status) {

        switch (status) {

            case PENDING_PAYMENT -> {

                notificationPublisher.enqueue(

                        "order-" + order.getId() + "-placed",

                        order.getUserId(),

                        order.getId(),

                        "ORDER_PLACED",

                        "Order Placed Successfully",

                        "Your ShopVerse order "
                                + order.getOrderNumber()
                                + " has been placed successfully. "
                                + "Please complete your payment.");
            }

            case CONFIRMED -> {

                notificationPublisher.enqueue(

                        "order-" + order.getId() + "-confirmed",

                        order.getUserId(),

                        order.getId(),

                        "ORDER_CONFIRMED",

                        "Order Confirmed",

                        "Your ShopVerse order "
                                + order.getOrderNumber()
                                + " has been confirmed successfully. "
                                + "We are preparing your order.");
            }

            case CANCELLED -> {

                notificationPublisher.enqueue(

                        "order-" + order.getId() + "-cancelled",

                        order.getUserId(),

                        order.getId(),

                        "ORDER_CANCELLED",

                        "Order Cancelled",

                        "Your ShopVerse order "
                                + order.getOrderNumber()
                                + " has been cancelled successfully.");
            }

            default -> {
                // Other notification types are handled
                // by Payment and Delivery Services.
            }
        }
    }

    private void recordHistory(
            Order order,
            OrderStatus previous,
            OrderStatus status,
            String description,
            String changedBy) {

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrder(order);
        history.setPreviousStatus(previous);
        history.setStatus(status);
        history.setDescription(description);
        history.setChangedBy(changedBy);

        historyRepository.saveAndFlush(history);
    }

    private Order findLocked(Long orderId) {

        return orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> notFound());
    }

    private ResponseStatusException notFound() {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found");
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }
}