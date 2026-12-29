package com.shopverse.order.repository;

import com.shopverse.order.entity.OrderItem;
import com.shopverse.order.entity.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findAllByOrder_IdOrderByIdAsc(
            Long orderId);

    long countByOrder_Id(Long orderId);

    boolean existsByOrder_UserIdAndProductIdAndOrder_Status(
            Long userId,
            Long productId,
            OrderStatus status);

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT i.productId FROM OrderItem i " +
            "WHERE i.order.id = :orderId")
    java.util.List<Long> findPaymentProductIds(
            @org.springframework.data.repository.query.Param("orderId") Long orderId);

}