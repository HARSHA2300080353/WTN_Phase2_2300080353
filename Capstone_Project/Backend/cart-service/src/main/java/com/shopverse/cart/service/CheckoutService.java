package com.shopverse.cart.service;

import com.shopverse.cart.dto.CartResponse;
import com.shopverse.cart.dto.CartItemResponse;
import com.shopverse.cart.dto.CheckoutItemResponse;
import com.shopverse.cart.dto.CheckoutValidationResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CheckoutService {

    private final CartService cartService;

    public CheckoutService(CartService cartService) {

        this.cartService = cartService;
    }

    @Transactional(readOnly = true)
    public CheckoutValidationResponse validateCheckout(
            Long userId) {

        CartResponse cart = cartService.getCart(userId);

        List<CheckoutItemResponse> checkoutItems = new ArrayList<>();

        List<String> errors = new ArrayList<>();

        if (cart.items().isEmpty()) {

            errors.add("Shopping cart is empty");

            return new CheckoutValidationResponse(
                    cart.cartId(),
                    userId,
                    false,
                    0,
                    0,
                    BigDecimal.ZERO,
                    checkoutItems,
                    errors,
                    "Checkout validation failed");
        }

        for (CartItemResponse item : cart.items()) {

            boolean valid = item.active()
                    && item.available()
                    && item.quantity() > 0
                    && item.quantity() <= 100
                    && item.unitPrice() != null
                    && item.unitPrice().signum() > 0;

            String message;

            if (!item.active()) {

                message = "Product is unavailable or inactive";

            } else if (item.quantity() < 1
                    || item.quantity() > 100) {

                message = "Invalid product quantity";

            } else if (!item.available()) {

                message = "Insufficient stock";

            } else if (item.unitPrice() == null
                    || item.unitPrice().signum() <= 0) {

                message = "Invalid product price";

            } else {

                message = "Product is ready for checkout";
            }

            if (!valid) {

                errors.add(
                        item.productName() + ": " + message);
            }

            checkoutItems.add(
                    new CheckoutItemResponse(
                            item.productId(),
                            item.productName(),
                            item.quantity(),
                            item.availableQuantity(),
                            item.unitPrice(),
                            item.subtotal(),
                            valid,
                            message));
        }

        boolean checkoutValid = errors.isEmpty();

        return new CheckoutValidationResponse(
                cart.cartId(),
                userId,
                checkoutValid,
                cart.totalItems(),
                cart.totalQuantity(),
                cart.totalAmount(),
                checkoutItems,
                errors,
                checkoutValid
                        ? "Checkout validation successful"
                        : "Checkout validation failed");
    }
}