package com.shopverse.order.repository;

import com.shopverse.order.entity.OrderStatusHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, Long> {

    List<OrderStatusHistory> findAllByOrder_IdOrderByChangedAtAscIdAsc(
            Long orderId);
}