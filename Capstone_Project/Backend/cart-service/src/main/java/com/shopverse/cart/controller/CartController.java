package com.shopverse.cart.controller;

import com.shopverse.cart.dto.*;
import com.shopverse.cart.service.CartService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {

        this.cartService = cartService;
    }

    @GetMapping("/status")
    public Map<String, String> status() {

        return Map.of(
                "service", "cart-service",
                "status", "UP",
                "message", "Cart and Wishlist Service is running");
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal AuthUser user) {

        return ResponseEntity.ok(
                cartService.getCart(user.id()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @AuthenticationPrincipal AuthUser user,
            @Valid @RequestBody AddCartItemRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cartService.addItem(
                        user.id(),
                        request));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable("itemId") @Positive Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        return ResponseEntity.ok(
                cartService.updateItem(
                        user.id(),
                        itemId,
                        request));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable("itemId") @Positive Long itemId) {

        cartService.removeItem(
                user.id(),
                itemId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal AuthUser user) {

        cartService.clearCart(user.id());

        return ResponseEntity.noContent().build();
    }
}