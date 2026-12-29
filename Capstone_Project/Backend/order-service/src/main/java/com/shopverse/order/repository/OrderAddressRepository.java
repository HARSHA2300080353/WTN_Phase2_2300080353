package com.shopverse.order.repository;

import com.shopverse.order.entity.OrderAddress;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderAddressRepository
        extends JpaRepository<OrderAddress, Long> {

    Optional<OrderAddress> findByOrder_Id(
            Long orderId);
}