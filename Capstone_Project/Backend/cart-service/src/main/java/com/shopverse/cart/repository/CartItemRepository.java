package com.shopverse.cart.repository;

import com.shopverse.cart.entity.CartItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository
        extends JpaRepository<CartItem, Long> {

    List<CartItem> findAllByCart_IdOrderByIdAsc(
            Long cartId);

    Optional<CartItem> findByCart_IdAndProductId(
            Long cartId,
            Long productId);

    Optional<CartItem> findByIdAndCart_UserId(
            Long id,
            Long userId);

    boolean existsByCart_IdAndProductId(
            Long cartId,
            Long productId);

    long countByCart_Id(Long cartId);

    void deleteAllByCart_Id(Long cartId);
}