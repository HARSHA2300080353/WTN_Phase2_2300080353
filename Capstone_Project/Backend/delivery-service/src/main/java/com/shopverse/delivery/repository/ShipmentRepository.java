package com.shopverse.delivery.repository;

import com.shopverse.delivery.entity.Shipment;
import com.shopverse.delivery.entity.ShipmentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository
                extends JpaRepository<Shipment, Long> {

        Optional<Shipment> findByOrderId(Long orderId);

        Optional<Shipment> findByOrderIdAndUserId(
                        Long orderId,
                        Long userId);

        Optional<Shipment> findByTrackingNumber(
                        String trackingNumber);

        Optional<Shipment> findByTrackingNumberAndUserId(
                        String trackingNumber,
                        Long userId);

        boolean existsByOrderId(Long orderId);

        boolean existsByTrackingNumber(String trackingNumber);

        Page<Shipment> findByUserId(
                        Long userId,
                        Pageable pageable);

        Page<Shipment> findByStatus(
                        ShipmentStatus status,
                        Pageable pageable);

        Page<Shipment> findByPendingStatusIsNotNull(
                        Pageable pageable);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
                        SELECT s
                        FROM Shipment s
                        WHERE s.orderId = :orderId
                        """)
        Optional<Shipment> findByOrderIdForUpdate(
                        @Param("orderId") Long orderId);

        @Query("""
                        SELECT s FROM Shipment s
                        WHERE s.id > :afterId
                        AND s.automationStartedAt IS NOT NULL
                        AND s.automationDurationSeconds IS NOT NULL
                        AND s.status <> :delivered
                        ORDER BY s.id ASC
                        """)
        List<Shipment> findAutomaticShipments(

                        @Param("afterId") Long afterId,

                        @Param("delivered") ShipmentStatus delivered,

                        Pageable pageable);
}