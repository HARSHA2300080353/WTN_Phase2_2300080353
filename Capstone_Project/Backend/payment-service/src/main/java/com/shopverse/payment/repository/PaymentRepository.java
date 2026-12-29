package com.shopverse.payment.repository;

import com.shopverse.payment.entity.Payment;
import com.shopverse.payment.entity.PaymentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    Optional<Payment> findByIdAndUserId(
            Long id, Long userId);

    Optional<Payment> findByOrderIdAndUserId(
            Long orderId, Long userId);

    Optional<Payment> findByRazorpayOrderId(
            String razorpayOrderId);

    Optional<Payment> findByRazorpayPaymentId(
            String razorpayPaymentId);

    boolean existsByOrderId(Long orderId);

    boolean existsByRazorpayPaymentId(
            String razorpayPaymentId);

    Page<Payment> findByUserId(
            Long userId, Pageable pageable);

    Page<Payment> findByUserIdAndStatus(
            Long userId,
            PaymentStatus status,
            Pageable pageable);

    Page<Payment> findByStatus(
            PaymentStatus status,
            Pageable pageable);

    Page<Payment> findByStatusAndOrderSynchronized(
            PaymentStatus status,
            boolean orderSynchronized,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :id")
    Optional<Payment> findByIdForUpdate(
            @Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p FROM Payment p
            WHERE p.orderId = :orderId
            """)
    Optional<Payment> findByOrderIdForUpdate(
            @Param("orderId") Long orderId);
}