package com.shopverse.cart.controller;

import com.shopverse.cart.dto.*;
import com.shopverse.cart.service.WishlistService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

        private final WishlistService wishlistService;

        public WishlistController(
                        WishlistService wishlistService) {

                this.wishlistService = wishlistService;
        }

        @GetMapping
        public ResponseEntity<WishlistResponse> getWishlist(
                        @AuthenticationPrincipal AuthUser user) {

                return ResponseEntity.ok(
                                wishlistService.getWishlist(user.id()));
        }

        @PostMapping("/items")
        public ResponseEntity<WishlistResponse> addItem(
                        @AuthenticationPrincipal AuthUser user,
                        @Valid @RequestBody AddWishlistItemRequest request) {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(wishlistService.addItem(
                                                user.id(),
                                                request));
        }

        @DeleteMapping("/items/{itemId}")
        public ResponseEntity<Void> removeItem(
                        @AuthenticationPrincipal AuthUser user,
                        @PathVariable("itemId") @Positive Long itemId) {

                wishlistService.removeItem(
                                user.id(),
                                itemId);

                return ResponseEntity.noContent().build();
        }

        @DeleteMapping("/clear")
        public ResponseEntity<Void> clearWishlist(
                        @AuthenticationPrincipal AuthUser user) {

                wishlistService.clearWishlist(user.id());

                return ResponseEntity.noContent().build();
        }

        @PostMapping("/items/{itemId}/move-to-cart")
        public ResponseEntity<CartResponse> moveToCart(
                        @AuthenticationPrincipal AuthUser user,
                        @PathVariable("itemId") @Positive Long itemId,
                        @Valid @RequestBody MoveToCartRequest request) {

                return ResponseEntity.ok(
                                wishlistService.moveToCart(
                                                user.id(),
                                                itemId,
                                                request));
        }
}