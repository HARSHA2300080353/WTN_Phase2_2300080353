package com.shopverse.order.service;

import com.shopverse.order.client.*;
import com.shopverse.order.dto.*;
import com.shopverse.order.entity.*;
import com.shopverse.order.repository.OrderRepository;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderPersistenceService persistenceService;
    private final OrderMapper mapper;
    private final UserClient userClient;
    private final CartClient cartClient;
    private final InventoryClient inventoryClient;

    public OrderService(
            OrderRepository orderRepository,
            OrderPersistenceService persistenceService,
            OrderMapper mapper,
            UserClient userClient,
            CartClient cartClient,
            InventoryClient inventoryClient) {

        this.orderRepository = orderRepository;
        this.persistenceService = persistenceService;
        this.mapper = mapper;
        this.userClient = userClient;
        this.cartClient = cartClient;
        this.inventoryClient = inventoryClient;
    }

    public OrderResponse placeOrder(
            AuthUser user,
            PlaceOrderRequest request,
            String authorizationHeader) {

        AddressInfo address = userClient.getAddress(
                user.id(),
                request.addressId(),
                authorizationHeader);

        CartInfo cart = cartClient.getCart(
                user.id(),
                authorizationHeader);

        validateCart(cart);

        OrderResponse order = persistenceService.createOrder(
                user,
                cart,
                address);

        try {

            for (OrderItemResponse item : order.items()) {

                StockReservationResponse reservation = inventoryClient.reserveStock(
                        order.id(),
                        item.productId(),
                        item.quantity());

                if (reservation.quantity() != item.quantity()) {

                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Reservation quantity mismatch");
                }
            }

        } catch (RuntimeException ex) {

            boolean cleanupSuccessful = releaseAllReservations(
                    order.id(),
                    order.items());

            persistenceService.markReservationFailure(
                    order.id(),
                    cleanupSuccessful);

            if (!cleanupSuccessful) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Order " + order.id()
                                + " requires inventory cleanup");
            }

            if (ex instanceof ResponseStatusException statusEx) {

                throw new ResponseStatusException(
                        statusEx.getStatusCode(),
                        "Order " + order.id()
                                + " could not reserve stock");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Order reservation failed");
        }

        return persistenceService.markReserved(order.id());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(
            Long userId,
            Long orderId) {

        Order order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> notFound());

        return mapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> getMyOrders(
            Long userId,
            OrderStatus status,
            int page,
            int size) {

        Pageable pageable = createPageable(page, size);

        Page<Order> orders = status == null

                ? orderRepository.findByUserId(
                        userId, pageable)

                : orderRepository.findByUserIdAndStatus(
                        userId, status, pageable);

        return PageResponse.from(
                orders.map(mapper::toSummary));
    }

    public OrderResponse cancelOrder(
            Long userId,
            Long orderId,
            CancelOrderRequest request) {

        OrderResponse order = persistenceService.beginCancellation(
                orderId,
                userId,
                request.reason());

        if (order.status() == OrderStatus.CANCELLED) {
            return order;
        }

        boolean released = releaseAllReservations(
                orderId,
                order.items());

        if (!released) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Inventory release incomplete. Retry cancellation");
        }

        return persistenceService.finishCancellation(orderId);
    }

    @Transactional(readOnly = true)
    public OrderResponse getAdminOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> notFound());

        return mapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> getAllOrders(
            OrderStatus status,
            PaymentStatus paymentStatus,
            int page,
            int size) {

        Pageable pageable = createPageable(page, size);

        Page<Order> orders;

        if (status != null && paymentStatus != null) {

            orders = orderRepository
                    .findByStatusAndPaymentStatus(
                            status,
                            paymentStatus,
                            pageable);

        } else if (status != null) {

            orders = orderRepository.findByStatus(
                    status, pageable);

        } else if (paymentStatus != null) {

            orders = orderRepository.findByPaymentStatus(
                    paymentStatus, pageable);

        } else {

            orders = orderRepository.findAll(pageable);
        }

        return PageResponse.from(
                orders.map(mapper::toSummary));
    }

    public OrderResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request) {

        return persistenceService.updateStatus(
                orderId,
                request);
    }

    private boolean releaseAllReservations(
            Long orderId,
            List<OrderItemResponse> items) {

        boolean successful = true;

        for (OrderItemResponse item : items) {

            StockReservationResponse reservation;

            try {

                reservation = inventoryClient.getReservation(
                        orderId,
                        item.productId());

            } catch (ResponseStatusException ex) {

                if (ex.getStatusCode().value() != 404) {
                    successful = false;
                }

                continue;

            } catch (RuntimeException ex) {

                successful = false;
                continue;
            }

            try {

                if ("RESERVED".equals(reservation.status())) {

                    inventoryClient.releaseReservation(
                            orderId,
                            item.productId());

                } else if (!"RELEASED".equals(
                        reservation.status())) {

                    successful = false;
                }

            } catch (RuntimeException ex) {

                successful = false;
            }
        }

        return successful;
    }

    private void validateCart(CartInfo cart) {

        if (cart.items().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Shopping cart is empty");
        }

        if (!cart.checkoutEligible()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shopping cart is not eligible for checkout");
        }

        Set<Long> productIds = new HashSet<>();

        for (CartItemInfo item : cart.items()) {

            if (item.productId() == null
                    || item.productId() <= 0
                    || item.sku() == null
                    || item.productName() == null
                    || !item.active()
                    || !item.available()
                    || item.quantity() < 1
                    || item.quantity() > 100
                    || item.availableQuantity() < item.quantity()
                    || item.unitPrice() == null
                    || item.unitPrice().signum() <= 0
                    || !productIds.add(item.productId())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cart contains invalid or unavailable products");
            }
        }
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
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")));
    }

    private ResponseStatusException notFound() {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found");
    }
}