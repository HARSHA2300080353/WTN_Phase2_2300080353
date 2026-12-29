package com.shopverse.delivery.service;

import com.shopverse.delivery.client.AutomaticDeliveryOrderClient;

import com.shopverse.delivery.dto.AutomaticOrderInfo;

import com.shopverse.delivery.dto.ShipmentResponse;
import com.shopverse.delivery.dto.UpdateShipmentStatusRequest;

import com.shopverse.delivery.entity.Shipment;
import com.shopverse.delivery.entity.ShipmentStatus;

import com.shopverse.delivery.repository.ShipmentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@ConditionalOnProperty(name = "shopverse.delivery.automation.enabled", havingValue = "true")
public class AutomaticShipmentScheduler {

    private static final Logger logger = LoggerFactory.getLogger(
            AutomaticShipmentScheduler.class);

    private final AutomaticDeliveryOrderClient orderClient;

    private final ShipmentPersistenceService persistenceService;

    private final ShipmentRepository shipmentRepository;

    private final LocalDateTime confirmedFrom;

    private final long durationSeconds;

    public AutomaticShipmentScheduler(

            AutomaticDeliveryOrderClient orderClient,

            ShipmentPersistenceService persistenceService,

            ShipmentRepository shipmentRepository,

            @Value("${shopverse.delivery.automation.confirmed-from}") String confirmedFrom,

            @Value("${shopverse.delivery.automation.duration-seconds:172800}") long durationSeconds) {

        this.orderClient = orderClient;

        this.persistenceService = persistenceService;

        this.shipmentRepository = shipmentRepository;

        this.confirmedFrom = LocalDateTime.parse(confirmedFrom);

        if (durationSeconds != 120
                && durationSeconds != 172800) {

            throw new IllegalArgumentException(

                    "Automation duration must be 120 or 172800 seconds");
        }

        this.durationSeconds = durationSeconds;

        logger.info(

                "Demo delivery automation enabled. Duration: {} seconds",

                durationSeconds);
    }

    @Scheduled(fixedDelayString = "${shopverse.delivery.automation.poll-ms:10000}", initialDelay = 5000)
    public void processAutomaticDeliveries() {

        try {

            createEligibleShipments();

        } catch (Exception ex) {

            logger.warn(

                    "Automatic shipment discovery will retry: {}",

                    ex.getClass().getSimpleName());
        }

        try {

            progressAutomaticShipments();

        } catch (Exception ex) {

            logger.warn(

                    "Automatic delivery progression will retry: {}",

                    ex.getClass().getSimpleName());
        }
    }

    private void createEligibleShipments() {

        long afterId = 0;

        while (true) {

            List<AutomaticOrderInfo> orders = orderClient.getEligibleOrders(

                    afterId,

                    confirmedFrom);

            if (orders.isEmpty()) {

                return;
            }

            for (AutomaticOrderInfo candidate : orders) {

                afterId = candidate.id();

                try {

                    if (shipmentRepository.existsByOrderId(
                            candidate.id())) {

                        continue;
                    }

                    AutomaticOrderInfo order = orderClient.getOrder(
                            candidate.id());

                    if (!"CONFIRMED".equals(
                            order.status())) {

                        continue;
                    }

                    ShipmentResponse shipment = persistenceService
                            .createAutomaticShipment(

                                    order,

                                    durationSeconds);

                    logger.info(

                            "Automatic shipment created for order {}",

                            shipment.orderId());

                } catch (Exception ex) {

                    logger.warn(

                            "Shipment creation will retry for order {}: {}",

                            candidate.id(),

                            ex.getClass().getSimpleName());
                }
            }

            if (orders.size() < 50) {

                return;
            }
        }
    }

    private void progressAutomaticShipments() {

        long afterId = 0;

        while (true) {

            List<Shipment> shipments = shipmentRepository.findAutomaticShipments(

                    afterId,

                    ShipmentStatus.DELIVERED,

                    PageRequest.of(0, 50));

            if (shipments.isEmpty()) {

                return;
            }

            for (Shipment shipment : shipments) {

                afterId = shipment.getId();

                try {

                    progressShipment(shipment);

                } catch (Exception ex) {

                    logger.warn(

                            "Automatic shipment update will retry for order {}: {}",

                            shipment.getOrderId(),

                            ex.getClass().getSimpleName());
                }
            }

            if (shipments.size() < 50) {

                return;
            }
        }
    }

    private void progressShipment(Shipment shipment) {

        Long orderId = shipment.getOrderId();

        LocalDateTime startedAt = shipment.getAutomationStartedAt();

        long duration = shipment.getAutomationDurationSeconds();

        for (int attempt = 0; attempt < 4; attempt++) {

            PendingShipmentUpdate pending = persistenceService.getPendingUpdate(
                    orderId);

            if (pending != null) {

                synchronize(pending);

                continue;
            }

            ShipmentResponse current = persistenceService.getAdminShipment(
                    orderId);

            ShipmentStatus nextStatus = switch (current.status()) {

                case CONFIRMED ->
                    ShipmentStatus.PROCESSING;

                case PROCESSING ->
                    ShipmentStatus.SHIPPED;

                case SHIPPED ->
                    ShipmentStatus.OUT_FOR_DELIVERY;

                case OUT_FOR_DELIVERY ->
                    ShipmentStatus.DELIVERED;

                case DELIVERED -> null;
            };

            if (nextStatus == null) {

                return;
            }

            long dueAfterSeconds = switch (nextStatus) {

                case PROCESSING ->
                    duration / 8;

                case SHIPPED ->
                    duration / 2;

                case OUT_FOR_DELIVERY ->
                    (duration * 7) / 8;

                case DELIVERED ->
                    duration;

                default -> 0;
            };

            LocalDateTime dueAt = startedAt.plusSeconds(dueAfterSeconds);

            if (LocalDateTime.now().isBefore(dueAt)) {

                return;
            }

            String location = switch (nextStatus) {

                case PROCESSING ->
                    "Simulated Warehouse";

                case SHIPPED ->
                    "Simulated Dispatch Hub";

                case OUT_FOR_DELIVERY ->
                    "Simulated Local Delivery Hub";

                case DELIVERED ->
                    "Simulated Delivery Destination";

                default ->
                    "Simulated Warehouse";
            };

            String description = switch (nextStatus) {

                case PROCESSING ->
                    "Demo automation: order preparation completed";

                case SHIPPED ->
                    "Demo automation: shipment dispatched";

                case OUT_FOR_DELIVERY ->
                    "Demo automation: shipment out for delivery";

                case DELIVERED ->
                    "Demo automation: simulated delivery completed";

                default ->
                    "Demo automation: shipment updated";
            };

            UpdateShipmentStatusRequest request = new UpdateShipmentStatusRequest(

                    nextStatus,

                    location,

                    description);

            PendingShipmentUpdate update = persistenceService.prepareUpdate(

                    orderId,

                    request,

                    0L);

            synchronize(update);
        }
    }

    private void synchronize(
            PendingShipmentUpdate update) {

        AutomaticOrderInfo order = orderClient.getOrder(
                update.orderId());

        validateMatchingOrder(order, update);

        String targetStatus = update.targetStatus().name();

        if (targetStatus.equals(order.status())) {

            persistenceService.completeUpdate(update);

            return;
        }

        if (!update.previousStatus().name()
                .equals(order.status())) {

            throw new IllegalStateException(

                    "Order and shipment statuses are inconsistent");
        }

        AutomaticOrderInfo updatedOrder = orderClient.updateStatus(

                update.orderId(),

                update.targetStatus(),

                update.description());

        validateMatchingOrder(updatedOrder, update);

        if (!targetStatus.equals(updatedOrder.status())) {

            throw new IllegalStateException(

                    "Order status synchronization incomplete");
        }

        persistenceService.completeUpdate(update);

        logger.info(

                "Automatic shipment status updated. Order: {}, status: {}",

                update.orderId(),

                update.targetStatus());
    }

    private void validateMatchingOrder(

            AutomaticOrderInfo order,

            PendingShipmentUpdate update) {

        if (!Objects.equals(
                order.id(),
                update.orderId())

                || !Objects.equals(
                        order.userId(),
                        update.userId())

                || !Objects.equals(
                        order.orderNumber(),
                        update.orderNumber())

                || !"PAID".equals(
                        order.paymentStatus())

                || !Boolean.TRUE.equals(
                        order.inventoryConfirmed())) {

            throw new IllegalStateException(

                    "Shipment does not match the eligible order");
        }
    }
}