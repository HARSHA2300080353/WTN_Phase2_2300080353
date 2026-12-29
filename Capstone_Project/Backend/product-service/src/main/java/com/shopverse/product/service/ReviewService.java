package com.shopverse.product.service;

import com.shopverse.product.dto.AuthUser;
import com.shopverse.product.dto.PageResponse;
import com.shopverse.product.dto.ReviewRequest;
import com.shopverse.product.dto.ReviewResponse;

import com.shopverse.product.entity.Product;
import com.shopverse.product.entity.Review;

import com.shopverse.product.repository.ProductRepository;
import com.shopverse.product.repository.ReviewRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            ProductRepository productRepository) {

        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    public ReviewResponse createReview(
            Long productId,
            AuthUser user,
            ReviewRequest request) {

        Product product = findActiveProduct(productId);

        if (reviewRepository.existsByProduct_IdAndUserId(
                productId, user.id())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this product");
        }

        Review review = new Review();

        review.setProduct(product);
        review.setUserId(user.id());
        review.setCustomerName(user.name());
        review.setRating(request.rating());
        review.setComment(request.comment());

        return toResponse(
                reviewRepository.saveAndFlush(review));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getProductReviews(
            Long productId, int page, int size) {

        findActiveProduct(productId);

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
                        .and(Sort.by("id").descending()));

        Page<ReviewResponse> result = reviewRepository
                .findByProduct_Id(productId, pageable)
                .map(this::toResponse);

        return PageResponse.from(result);
    }

    public ReviewResponse updateReview(
            Long reviewId,
            AuthUser user,
            ReviewRequest request) {

        Review review = reviewRepository
                .findByIdAndUserId(reviewId, user.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Review not found"));

        findActiveProduct(review.getProduct().getId());

        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setCustomerName(user.name());

        return toResponse(
                reviewRepository.saveAndFlush(review));
    }

    public void deleteReview(
            Long reviewId, AuthUser user) {

        Review review;

        if ("ADMIN".equals(user.role())) {

            review = reviewRepository.findById(reviewId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Review not found"));

        } else {

            review = reviewRepository
                    .findByIdAndUserId(reviewId, user.id())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Review not found"));
        }

        reviewRepository.delete(review);
    }

    private Product findActiveProduct(Long productId) {

        return productRepository
                .findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"));
    }

    private ReviewResponse toResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getUserId(),
                review.getCustomerName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt());
    }
}