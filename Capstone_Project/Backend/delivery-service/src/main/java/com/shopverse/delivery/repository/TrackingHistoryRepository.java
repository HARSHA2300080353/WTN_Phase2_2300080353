package com.shopverse.delivery.repository;

import com.shopverse.delivery.entity.TrackingHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrackingHistoryRepository
        extends JpaRepository<TrackingHistory, Long> {

    List<TrackingHistory> findAllByShipment_IdOrderByCreatedAtAscIdAsc(
            Long shipmentId);
}