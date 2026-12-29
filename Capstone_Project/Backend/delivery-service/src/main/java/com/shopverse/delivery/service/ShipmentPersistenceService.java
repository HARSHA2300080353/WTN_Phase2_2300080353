package com.shopverse.delivery.service;

import com.shopverse.delivery.dto.*;
import com.shopverse.delivery.entity.Shipment;
import com.shopverse.delivery.entity.ShipmentStatus;
import com.shopverse.delivery.entity.TrackingHistory;
import com.shopverse.delivery.repository.ShipmentRepository;
import com.shopverse.delivery.repository.TrackingHistoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ShipmentPersistenceService {

    private final ShipmentRepository shipmentRepository;
    private final TrackingHistoryRepository historyRepository;
    private final NotificationPublisher notificationPublisher;

    public ShipmentPersistenceService(
            ShipmentRepository shipmentRepository,
            TrackingHistoryRepository historyRepository,
            NotificationPublisher notificationPublisher) {

        this.shipmentRepository = shipmentRepository;
        this.historyRepository = historyRepository;
        this.notificationPublisher = notificationPublisher;
    }

    @Transactional
    public ShipmentResponse createShipment(
            OrderInfo order,
            CreateShipmentRequest request,
            Long adminId) {

        if (shipmentRepository.existsByOrderId(order.id())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shipment already exists for this order");
        }

        Shipment shipment = new Shipment();

        shipment.setOrderId(order.id());

        shipment.setOrderNumber(order.orderNumber());

        shipment.setUserId(order.userId());

        shipment.setTrackingNumber(generateTrackingNumber());

        shipment.setCourierName(request.courierName().trim());

        shipment.setEstimatedDeliveryDate(
                request.estimatedDeliveryDate());

        shipment.setStatus(ShipmentStatus.CONFIRMED);

        shipment.setCurrentLocation(request.location().trim());

        Shipment savedShipment = shipmentRepository.saveAndFlush(shipment);

        addHistory(
                savedShipment,
                null,
                ShipmentStatus.CONFIRMED,
                savedShipment.getCurrentLocation(),
                "Shipment created successfully",
                adminId);

        publishShipmentNotification(
                savedShipment,
                ShipmentStatus.CONFIRMED);

        return ShipmentMapper.toShipmentResponse(savedShipment);
    }

    @Transactional(readOnly = true)
    public boolean existsByOrderId(Long orderId) {

        return shipmentRepository.existsByOrderId(orderId);
    }

    @Transactional
    public PendingShipmentUpdate prepareUpdate(
            Long orderId,
            UpdateShipmentStatusRequest request,
            Long adminId) {

        Shipment shipment = findForUpdate(orderId);

        if (shipment.getPendingStatus() != null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A status update is pending. Retry synchronization first");
        }

        ShipmentStatus currentStatus = shipment.getStatus();

        ShipmentStatus targetStatus = request.status();

        validateTransition(currentStatus, targetStatus);

        String description = request.description();

        if (description == null || description.isBlank()) {

            description = "Shipment status updated to "
                    + targetStatus.name()
                            .replace('_', ' ')
                            .toLowerCase(Locale.ROOT);

        } else {

            description = description.trim();
        }

        shipment.setPendingStatus(targetStatus);

        shipment.setPendingLocation(request.location().trim());

        shipment.setPendingDescription(description);

        shipment.setPendingChangedBy(adminId);

        shipmentRepository.saveAndFlush(shipment);

        return toPendingUpdate(shipment);
    }

    @Transactional
    public ShipmentResponse createAutomaticShipment(

            AutomaticOrderInfo order,

            long durationSeconds) {

        if (!"CONFIRMED".equals(order.status())
                || !"PAID".equals(order.paymentStatus())
                || !Boolean.TRUE.equals(
                        order.inventoryConfirmed())
                || order.confirmedAt() == null) {

            throw new ResponseStatusException(

                    HttpStatus.CONFLICT,

                    "Order is not eligible for automatic shipment");
        }

        if (shipmentRepository.existsByOrderId(order.id())) {

            return getAdminShipment(order.id());
        }

        LocalDateTime deliveryDeadline = order.confirmedAt().plusSeconds(
                durationSeconds);

        CreateShipmentRequest request = new CreateShipmentRequest(

                order.id(),

                "ShopVerse Demo Logistics",

                deliveryDeadline.toLocalDate(),

                "Simulated Warehouse");

        createShipment(

                order.toOrderInfo(),

                request,

                0L);

        Shipment shipment = findForUpdate(order.id());

        shipment.setAutomationStartedAt(
                order.confirmedAt());

        shipment.setAutomationDurationSeconds(
                durationSeconds);

        Shipment savedShipment = shipmentRepository.saveAndFlush(shipment);

        return ShipmentMapper.toShipmentResponse(
                savedShipment);
    }

    @Transactional(readOnly = true)
    public PendingShipmentUpdate getPendingUpdate(
            Long orderId) {

        Shipment shipment = findByOrderId(orderId);

        if (shipment.getPendingStatus() == null) {
            return null;
        }

        return toPendingUpdate(shipment);
    }

    @Transactional
    public ShipmentResponse completeUpdate(
            PendingShipmentUpdate update) {

        Shipment shipment = findForUpdate(update.orderId());

        if (shipment.getStatus() == update.targetStatus()) {

            return ShipmentMapper.toShipmentResponse(shipment);
        }

        if (shipment.getStatus() != update.previousStatus()
                || shipment.getPendingStatus() != update.targetStatus()
                || !update.equals(toPendingUpdate(shipment))) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shipment state changed. Refresh shipment details");
        }

        ShipmentStatus previousStatus = shipment.getStatus();

        ShipmentStatus newStatus = shipment.getPendingStatus();

        String location = shipment.getPendingLocation();

        String description = shipment.getPendingDescription();

        Long changedBy = shipment.getPendingChangedBy();

        shipment.setStatus(newStatus);

        shipment.setCurrentLocation(location);

        if (newStatus == ShipmentStatus.SHIPPED) {

            shipment.setShippedAt(LocalDateTime.now());
        }

        if (newStatus == ShipmentStatus.DELIVERED) {

            shipment.setDeliveredAt(LocalDateTime.now());
        }

        shipment.setPendingStatus(null);

        shipment.setPendingLocation(null);

        shipment.setPendingDescription(null);

        shipment.setPendingChangedBy(null);

        Shipment savedShipment = shipmentRepository.saveAndFlush(shipment);

        addHistory(
                savedShipment,
                previousStatus,
                newStatus,
                location,
                description,
                changedBy);

        publishShipmentNotification(
                savedShipment,
                newStatus);

        return ShipmentMapper.toShipmentResponse(savedShipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getCustomerShipment(
            Long orderId,
            Long userId) {

        Shipment shipment = shipmentRepository.findByOrderIdAndUserId(
                orderId, userId)
                .orElseThrow(this::shipmentNotFound);

        return ShipmentMapper.toShipmentResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse trackCustomerShipment(
            String trackingNumber,
            Long userId) {

        String normalizedTrackingNumber = trackingNumber.trim()
                .toUpperCase(Locale.ROOT);

        Shipment shipment = shipmentRepository.findByTrackingNumberAndUserId(
                normalizedTrackingNumber,
                userId)
                .orElseThrow(this::shipmentNotFound);

        return ShipmentMapper.toShipmentResponse(shipment);
    }

    @Transactional(readOnly = true)
    public List<TrackingHistoryResponse> getCustomerHistory(
            Long orderId,
            Long userId) {

        Shipment shipment = shipmentRepository.findByOrderIdAndUserId(
                orderId, userId)
                .orElseThrow(this::shipmentNotFound);

        return getHistory(shipment.getId());
    }

    @Transactional(readOnly = true)
    public PageResponse<ShipmentResponse> getCustomerShipments(
            Long userId,
            int page,
            int size) {

        Pageable pageable = createPageable(page, size);

        Page<ShipmentResponse> result = shipmentRepository.findByUserId(userId, pageable)
                .map(ShipmentMapper::toShipmentResponse);

        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getAdminShipment(
            Long orderId) {

        return ShipmentMapper.toShipmentResponse(
                findByOrderId(orderId));
    }

    @Transactional(readOnly = true)
    public List<TrackingHistoryResponse> getAdminHistory(
            Long orderId) {

        Shipment shipment = findByOrderId(orderId);

        return getHistory(shipment.getId());
    }

    @Transactional(readOnly = true)
    public PageResponse<ShipmentResponse> getAllShipments(
            ShipmentStatus status,
            int page,
            int size) {

        Pageable pageable = createPageable(page, size);

        Page<Shipment> shipments;

        if (status == null) {

            shipments = shipmentRepository.findAll(pageable);

        } else {

            shipments = shipmentRepository.findByStatus(
                    status, pageable);
        }

        return PageResponse.from(
                shipments.map(
                        ShipmentMapper::toShipmentResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ShipmentResponse> getPendingShipments(
            int page,
            int size) {

        Pageable pageable = createPageable(page, size);

        return PageResponse.from(
                shipmentRepository
                        .findByPendingStatusIsNotNull(pageable)
                        .map(ShipmentMapper::toShipmentResponse));
    }

    private Shipment findByOrderId(Long orderId) {

        return shipmentRepository.findByOrderId(orderId)
                .orElseThrow(this::shipmentNotFound);
    }

    private Shipment findForUpdate(Long orderId) {

        return shipmentRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(this::shipmentNotFound);
    }

    private ResponseStatusException shipmentNotFound() {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Shipment not found");
    }

    private List<TrackingHistoryResponse> getHistory(
            Long shipmentId) {

        return historyRepository
                .findAllByShipment_IdOrderByCreatedAtAscIdAsc(
                        shipmentId)
                .stream()
                .map(ShipmentMapper::toHistoryResponse)
                .toList();
    }

    private void addHistory(
            Shipment shipment,
            ShipmentStatus previousStatus,
            ShipmentStatus status,
            String location,
            String description,
            Long changedBy) {

        TrackingHistory history = new TrackingHistory();

        history.setShipment(shipment);

        history.setPreviousStatus(previousStatus);

        history.setStatus(status);

        history.setLocation(location);

        history.setDescription(description);

        history.setChangedBy(changedBy);

        historyRepository.save(history);
    }

    private PendingShipmentUpdate toPendingUpdate(
            Shipment shipment) {

        return new PendingShipmentUpdate(

                shipment.getOrderId(),

                shipment.getOrderNumber(),

                shipment.getUserId(),

                shipment.getStatus(),

                shipment.getPendingStatus(),

                shipment.getPendingLocation(),

                shipment.getPendingDescription(),

                shipment.getPendingChangedBy());
    }

    private void publishShipmentNotification(
            Shipment shipment,
            ShipmentStatus status) {

        Long userId = shipment.getUserId();

        Long orderId = shipment.getOrderId();

        String orderNumber = shipment.getOrderNumber();

        String eventPrefix = "delivery-" + orderId + "-";

        switch (status) {

            case CONFIRMED -> {

                notificationPublisher.enqueue(

                        eventPrefix + "created",

                        userId,

                        orderId,

                        "SHIPMENT_CREATED",

                        "Shipment Created",

                        "A shipment has been created for your "
                                + "ShopVerse order "
                                + orderNumber
                                + ". You can now track your delivery.");
            }

            case PROCESSING -> {

                notificationPublisher.enqueue(

                        eventPrefix + "processing",

                        userId,

                        orderId,

                        "GENERAL",

                        "Order Processing",

                        "Your ShopVerse order "
                                + orderNumber
                                + " is being prepared for shipping.");
            }

            case SHIPPED -> {

                notificationPublisher.enqueue(

                        eventPrefix + "shipped",

                        userId,

                        orderId,

                        "ORDER_SHIPPED",

                        "Order Shipped",

                        "Your ShopVerse order "
                                + orderNumber
                                + " has been shipped and is on its way.");
            }

            case OUT_FOR_DELIVERY -> {

                notificationPublisher.enqueue(

                        eventPrefix + "out-for-delivery",

                        userId,

                        orderId,

                        "OUT_FOR_DELIVERY",

                        "Out for Delivery",

                        "Good news! Your ShopVerse order "
                                + orderNumber
                                + " is out for delivery.");
            }

            case DELIVERED -> {

                notificationPublisher.enqueue(

                        eventPrefix + "delivered",

                        userId,

                        orderId,

                        "ORDER_DELIVERED",

                        "Order Delivered",

                        "Your ShopVerse order "
                                + orderNumber
                                + " has been delivered successfully. "
                                + "Thank you for shopping with ShopVerse!");
            }
        }
    }

    private void validateTransition(
            ShipmentStatus current,
            ShipmentStatus target) {

        boolean valid = switch (current) {

            case CONFIRMED ->
                target == ShipmentStatus.PROCESSING;

            case PROCESSING ->
                target == ShipmentStatus.SHIPPED;

            case SHIPPED ->
                target == ShipmentStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                target == ShipmentStatus.DELIVERED;

            case DELIVERED -> false;
        };

        if (!valid) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid shipment status transition from "
                            + current + " to " + target);
        }
    }

    private String generateTrackingNumber() {

        String trackingNumber;

        do {

            trackingNumber = "SVT-"
                    + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .toUpperCase(Locale.ROOT);

        } while (shipmentRepository.existsByTrackingNumber(
                trackingNumber));

        return trackingNumber;
    }

    private Pageable createPageable(
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"));
    }
}