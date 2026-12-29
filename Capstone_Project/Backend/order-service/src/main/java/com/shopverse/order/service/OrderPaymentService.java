package com.shopverse.order.service;

import com.shopverse.order.client.InventoryClient;
import com.shopverse.order.dto.InternalPaymentStartRequest;
import com.shopverse.order.dto.OrderResponse;
import com.shopverse.order.dto.PaymentUpdateRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderPaymentService {

        private static final Logger log = LoggerFactory.getLogger(OrderPaymentService.class);

        private final OrderPersistenceService persistenceService;

        private final InventoryClient inventoryClient;

        public OrderPaymentService(
                        OrderPersistenceService persistenceService,
                        InventoryClient inventoryClient) {

                this.persistenceService = persistenceService;
                this.inventoryClient = inventoryClient;
        }

        public OrderResponse startPayment(
                        Long orderId,
                        InternalPaymentStartRequest request) {

                return persistenceService.beginPayment(
                                orderId,
                                request);
        }

        public OrderResponse confirmPayment(
                        Long orderId,
                        PaymentUpdateRequest request) {

                OrderResponse order = persistenceService.markPaymentCaptured(
                                orderId,
                                request);

                if (order.inventoryConfirmed()) {

                        return order;
                }

                List<Long> productIds = persistenceService.getPaymentProductIds(
                                orderId);

                if (productIds.isEmpty()) {

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Payment recorded but order items unavailable");
                }

                try {

                        for (Long productId : productIds) {

                                inventoryClient.confirmReservation(
                                                orderId,
                                                productId);
                        }

                } catch (ResponseStatusException ex) {

                        log.warn(
                                        "Inventory synchronization pending for order {}",
                                        orderId);

                        throw new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Payment recorded. Inventory confirmation pending");
                }

                OrderResponse confirmedOrder = persistenceService.finishPaymentConfirmation(
                                orderId,
                                request.paymentReference());

                log.info(
                                "Payment and inventory confirmed for order {}",
                                orderId);

                return confirmedOrder;
        }
}