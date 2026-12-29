package com.shopverse.cart.controller;

import com.shopverse.cart.dto.AuthUser;
import com.shopverse.cart.dto.CheckoutValidationResponse;
import com.shopverse.cart.service.CheckoutService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(
            CheckoutService checkoutService) {

        this.checkoutService = checkoutService;
    }

    @PostMapping("/validate")
    public ResponseEntity<CheckoutValidationResponse> validateCheckout(
            @AuthenticationPrincipal AuthUser user) {

        return ResponseEntity.ok(
                checkoutService.validateCheckout(
                        user.id()));
    }
}