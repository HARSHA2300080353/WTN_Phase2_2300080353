package com.shopverse.inventory.repository;

import com.shopverse.inventory.entity.StockReservation;
import com.shopverse.inventory.entity.ReservationStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation> findByInventory_ProductIdAndOrderId(
            Long productId,
            Long orderId);

    List<StockReservation> findAllByOrderIdOrderByIdAsc(
            Long orderId);

    List<StockReservation> findAllByOrderIdAndStatus(
            Long orderId,
            ReservationStatus status);

    boolean existsByInventory_ProductIdAndOrderId(
            Long productId,
            Long orderId);
}