package com.shopverse.payment.repository;

import com.shopverse.payment.entity.PaymentTransaction;
import com.shopverse.payment.entity.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentTransactionRepository
        extends JpaRepository<PaymentTransaction, Long> {

    List<PaymentTransaction> findAllByPayment_IdOrderByCreatedAtAscIdAsc(
            Long paymentId);

    Page<PaymentTransaction> findByPayment_Id(
            Long paymentId,
            Pageable pageable);

    Page<PaymentTransaction> findByTransactionType(
            TransactionType transactionType,
            Pageable pageable);

    long countByPayment_Id(Long paymentId);
}