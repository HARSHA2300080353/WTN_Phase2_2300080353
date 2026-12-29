package com.shopverse.product.repository;

import com.shopverse.product.entity.Review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    Page<Review> findByProduct_Id(
            Long productId, Pageable pageable);

    boolean existsByProduct_IdAndUserId(
            Long productId, Long userId);

    Optional<Review> findByIdAndUserId(
            Long id, Long userId);

    long countByProduct_Id(Long productId);

    @Query("""
            SELECT AVG(r.rating)
            FROM Review r
            WHERE r.product.id = :productId
            """)
    Double findAverageRating(
            @Param("productId") Long productId);
}