package com.shopverse.delivery.service;

import com.shopverse.delivery.client.OrderClient;
import com.shopverse.delivery.dto.*;
import com.shopverse.delivery.entity.ShipmentStatus;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeliveryService {

    private final OrderClient orderClient;

    private final ShipmentPersistenceService persistenceService;

    public DeliveryService(
            OrderClient orderClient,
            ShipmentPersistenceService persistenceService) {

        this.orderClient = orderClient;
        this.persistenceService = persistenceService;
    }

    public ShipmentResponse createShipment(
            CreateShipmentRequest request,
            AuthUser admin,
            String authorization) {

        requireRole(admin, "ADMIN");

        if (persistenceService.existsByOrderId(
                request.orderId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shipment already exists for this order");
        }

        OrderInfo order = orderClient.getOrder(
                request.orderId(),
                authorization);

        validatePaidOrder(order);

        if (!"CONFIRMED".equals(order.status())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed orders can be assigned a new shipment");
        }

        try {

            return persistenceService.createShipment(
                    order,
                    request,
                    admin.id());

        } catch (DataIntegrityViolationException e) {

            if (persistenceService.existsByOrderId(
                    request.orderId())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Shipment already exists for this order");
            }

            throw e;
        }
    }

    public ShipmentResponse updateShipmentStatus(
            Long orderId,
            UpdateShipmentStatusRequest request,
            AuthUser admin,
            String authorization) {

        requireRole(admin, "ADMIN");

        PendingShipmentUpdate update = persistenceService.prepareUpdate(
                orderId,
                request,
                admin.id());

        return synchronizeUpdate(
                update,
                authorization);
    }

    public ShipmentResponse retrySynchronization(
            Long orderId,
            AuthUser admin,
            String authorization) {

        requireRole(admin, "ADMIN");

        PendingShipmentUpdate update = persistenceService.getPendingUpdate(orderId);

        if (update == null) {

            return persistenceService.getAdminShipment(orderId);
        }

        return synchronizeUpdate(
                update,
                authorization);
    }

    private ShipmentResponse synchronizeUpdate(
            PendingShipmentUpdate update,
            String authorization) {

        OrderInfo order = orderClient.getOrder(
                update.orderId(),
                authorization);

        validateMatchingOrder(order, update);

        String currentOrderStatus = order.status();

        String targetStatus = update.targetStatus().name();

        if (targetStatus.equals(currentOrderStatus)) {

            return persistenceService.completeUpdate(update);
        }

        if (!update.previousStatus().name()
                .equals(currentOrderStatus)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order and shipment statuses are inconsistent");
        }

        OrderInfo updatedOrder;

        try {

            updatedOrder = orderClient.updateStatus(
                    update.orderId(),
                    update.targetStatus(),
                    update.description(),
                    authorization);

        } catch (ResponseStatusException e) {

            if (e.getStatusCode().value() != 409) {
                throw e;
            }

            updatedOrder = orderClient.getOrder(
                    update.orderId(),
                    authorization);

            if (!targetStatus.equals(updatedOrder.status())) {
                throw e;
            }
        }

        validateMatchingOrder(updatedOrder, update);

        if (!targetStatus.equals(updatedOrder.status())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order status could not be synchronized");
        }

        return persistenceService.completeUpdate(update);
    }

    private void validatePaidOrder(OrderInfo order) {

        if (!"PAID".equals(order.paymentStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order payment has not been completed");
        }

        if (!Boolean.TRUE.equals(
                order.inventoryConfirmed())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order inventory has not been confirmed");
        }
    }

    private void validateMatchingOrder(
            OrderInfo order,
            PendingShipmentUpdate update) {

        validatePaidOrder(order);

        if (!update.orderId().equals(order.id())
                || !update.userId().equals(order.userId())
                || !update.orderNumber().equals(
                        order.orderNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shipment does not match the order");
        }
    }

    public ShipmentResponse getCustomerShipment(
            Long orderId,
            AuthUser customer) {

        requireRole(customer, "CUSTOMER");

        return persistenceService.getCustomerShipment(
                orderId,
                customer.id());
    }

    public ShipmentResponse trackShipment(
            String trackingNumber,
            AuthUser customer) {

        requireRole(customer, "CUSTOMER");

        if (trackingNumber == null
                || trackingNumber.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tracking number is required");
        }

        return persistenceService.trackCustomerShipment(
                trackingNumber,
                customer.id());
    }

    public List<TrackingHistoryResponse> getCustomerHistory(
            Long orderId,
            AuthUser customer) {

        requireRole(customer, "CUSTOMER");

        return persistenceService.getCustomerHistory(
                orderId,
                customer.id());
    }

    public PageResponse<ShipmentResponse> getCustomerShipments(
            AuthUser customer,
            int page,
            int size) {

        requireRole(customer, "CUSTOMER");

        return persistenceService.getCustomerShipments(
                customer.id(),
                page,
                size);
    }

    public ShipmentResponse getAdminShipment(
            Long orderId,
            AuthUser admin) {

        requireRole(admin, "ADMIN");

        return persistenceService.getAdminShipment(orderId);
    }

    public List<TrackingHistoryResponse> getAdminHistory(
            Long orderId,
            AuthUser admin) {

        requireRole(admin, "ADMIN");

        return persistenceService.getAdminHistory(orderId);
    }

    public PageResponse<ShipmentResponse> getAllShipments(
            ShipmentStatus status,
            int page,
            int size,
            AuthUser admin) {

        requireRole(admin, "ADMIN");

        return persistenceService.getAllShipments(
                status,
                page,
                size);
    }

    public PageResponse<ShipmentResponse> getPendingShipments(
            int page,
            int size,
            AuthUser admin) {

        requireRole(admin, "ADMIN");

        return persistenceService.getPendingShipments(
                page,
                size);
    }

    private void requireRole(
            AuthUser user,
            String expectedRole) {

        if (user == null || user.id() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        if (!expectedRole.equals(user.role())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }
    }
}