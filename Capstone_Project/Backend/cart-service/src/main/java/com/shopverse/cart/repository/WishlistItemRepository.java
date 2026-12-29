package com.shopverse.cart.repository;

import com.shopverse.cart.entity.WishlistItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository
        extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findAllByWishlist_IdOrderByIdAsc(
            Long wishlistId);

    Optional<WishlistItem> findByWishlist_IdAndProductId(
            Long wishlistId,
            Long productId);

    Optional<WishlistItem> findByIdAndWishlist_UserId(
            Long id,
            Long userId);

    boolean existsByWishlist_IdAndProductId(
            Long wishlistId,
            Long productId);

    long countByWishlist_Id(Long wishlistId);

    void deleteAllByWishlist_Id(Long wishlistId);
}