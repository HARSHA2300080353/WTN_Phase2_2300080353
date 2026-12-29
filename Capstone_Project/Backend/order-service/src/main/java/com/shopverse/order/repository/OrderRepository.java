package com.shopverse.order.repository;

import com.shopverse.order.entity.Order;
import com.shopverse.order.entity.OrderStatus;
import com.shopverse.order.entity.PaymentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository
                extends JpaRepository<Order, Long> {

        Optional<Order> findByOrderNumber(
                        String orderNumber);

        Optional<Order> findByIdAndUserId(
                        Long id,
                        Long userId);

        Page<Order> findByUserId(
                        Long userId,
                        Pageable pageable);

        Page<Order> findByUserIdAndStatus(
                        Long userId,
                        OrderStatus status,
                        Pageable pageable);

        Page<Order> findByStatus(
                        OrderStatus status,
                        Pageable pageable);

        Page<Order> findByPaymentStatus(
                        PaymentStatus paymentStatus,
                        Pageable pageable);

        Page<Order> findByStatusAndPaymentStatus(
                        OrderStatus status,
                        PaymentStatus paymentStatus,
                        Pageable pageable);

        boolean existsByOrderNumber(String orderNumber);

        long countByUserId(Long userId);

        long countByStatus(OrderStatus status);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT o FROM Order o WHERE o.id = :id")
        Optional<Order> findByIdForUpdate(
                        @Param("id") Long id);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
                        SELECT o FROM Order o
                        WHERE o.id = :id AND o.userId = :userId
                        """)
        Optional<Order> findByIdAndUserIdForUpdate(
                        @Param("id") Long id,
                        @Param("userId") Long userId);

        @Query("""
                        SELECT o FROM Order o
                        WHERE o.id > :afterId
                        AND o.status = :status
                        AND o.paymentStatus = :paymentStatus
                        AND o.inventoryConfirmed = true
                        AND o.confirmedAt >= :confirmedFrom
                        ORDER BY o.id ASC
                        """)
        List<Order> findEligibleDeliveryOrders(

                        @Param("afterId") Long afterId,

                        @Param("status") OrderStatus status,

                        @Param("paymentStatus") PaymentStatus paymentStatus,

                        @Param("confirmedFrom") LocalDateTime confirmedFrom,

                        Pageable pageable);
}