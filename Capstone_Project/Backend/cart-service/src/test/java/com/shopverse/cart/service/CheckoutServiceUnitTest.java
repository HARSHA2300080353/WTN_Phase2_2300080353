package com.shopverse.cart.service;

import com.shopverse.cart.dto.CartResponse;
import com.shopverse.cart.dto.CartItemResponse;
import com.shopverse.cart.dto.CheckoutItemResponse;
import com.shopverse.cart.dto.CheckoutValidationResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceUnitTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private CheckoutService checkoutService;

    private CartItemResponse createItem(
            long id,
            String name,
            int quantity,
            boolean active,
            boolean available,
            BigDecimal price) {

        CartItemResponse item = mock(CartItemResponse.class);

        when(item.productId()).thenReturn(id);
        when(item.productName()).thenReturn(name);
        when(item.quantity()).thenReturn(quantity);
        when(item.active()).thenReturn(active);

        if (active) {
            when(item.available()).thenReturn(available);
        }

        when(item.availableQuantity()).thenReturn(50);
        when(item.unitPrice()).thenReturn(price);

        when(item.subtotal()).thenReturn(
                price.multiply(BigDecimal.valueOf(quantity)));

        return item;
    }

    private CartResponse createCart(
            List<CartItemResponse> items,
            int quantity,
            BigDecimal total) {

        CartResponse cart = mock(CartResponse.class);

        when(cart.cartId()).thenReturn(1L);
        when(cart.items()).thenReturn(items);

        if (!items.isEmpty()) {

            when(cart.totalItems()).thenReturn(items.size());
            when(cart.totalQuantity()).thenReturn(quantity);
            when(cart.totalAmount()).thenReturn(total);
        }

        when(cartService.getCart(1L)).thenReturn(cart);

        return cart;
    }

    private CheckoutItemResponse expectedItem(
            CartItemResponse item,
            boolean valid,
            String message) {

        return new CheckoutItemResponse(
                item.productId(),
                item.productName(),
                item.quantity(),
                item.availableQuantity(),
                item.unitPrice(),
                item.subtotal(),
                valid,
                message);
    }

    @Test
    void rejectEmptyShoppingCart() {

        createCart(List.of(), 0, BigDecimal.ZERO);

        CheckoutValidationResponse expected = new CheckoutValidationResponse(
                1L,
                1L,
                false,
                0,
                0,
                BigDecimal.ZERO,
                List.of(),
                List.of("Shopping cart is empty"),
                "Checkout validation failed");

        assertEquals(
                expected,
                checkoutService.validateCheckout(1L));
    }

    @Test
    void validateThreeProductCheckoutSuccessfully() {

        CartItemResponse headphones = createItem(
                1L, "Headphones", 1,
                true, true, new BigDecimal("1499.00"));

        CartItemResponse smartwatch = createItem(
                2L, "Smartwatch", 1,
                true, true, new BigDecimal("2999.00"));

        CartItemResponse charger = createItem(
                3L, "Charger", 1,
                true, true, new BigDecimal("499.00"));

        BigDecimal total = new BigDecimal("4997.00");

        createCart(
                List.of(headphones, smartwatch, charger),
                3,
                total);

        CheckoutValidationResponse expected = new CheckoutValidationResponse(
                1L,
                1L,
                true,
                3,
                3,
                total,
                List.of(
                        expectedItem(
                                headphones, true,
                                "Product is ready for checkout"),
                        expectedItem(
                                smartwatch, true,
                                "Product is ready for checkout"),
                        expectedItem(
                                charger, true,
                                "Product is ready for checkout")),
                List.of(),
                "Checkout validation successful");

        assertEquals(
                expected,
                checkoutService.validateCheckout(1L));
    }

    @Test
    void rejectInsufficientStock() {

        CartItemResponse item = createItem(
                1L, "Headphones", 2,
                true, false, new BigDecimal("1499.00"));

        assertInvalidCheckout(
                item,
                2,
                new BigDecimal("2998.00"),
                "Insufficient stock");
    }

    @Test
    void rejectInactiveProduct() {

        CartItemResponse item = createItem(
                1L, "Headphones", 1,
                false, false, new BigDecimal("1499.00"));

        assertInvalidCheckout(
                item,
                1,
                new BigDecimal("1499.00"),
                "Product is unavailable or inactive");
    }

    @Test
    void rejectInvalidQuantity() {

        CartItemResponse item = createItem(
                1L, "Headphones", 101,
                true, true, new BigDecimal("1499.00"));

        assertInvalidCheckout(
                item,
                101,
                new BigDecimal("151399.00"),
                "Invalid product quantity");
    }

    @Test
    void rejectInvalidProductPrice() {

        CartItemResponse item = createItem(
                1L, "Headphones", 1,
                true, true, BigDecimal.ZERO);

        assertInvalidCheckout(
                item,
                1,
                BigDecimal.ZERO,
                "Invalid product price");
    }

    private void assertInvalidCheckout(
            CartItemResponse item,
            int quantity,
            BigDecimal total,
            String error) {

        createCart(List.of(item), quantity, total);

        CheckoutValidationResponse expected = new CheckoutValidationResponse(
                1L,
                1L,
                false,
                1,
                quantity,
                total,
                List.of(expectedItem(item, false, error)),
                List.of(item.productName() + ": " + error),
                "Checkout validation failed");

        assertEquals(
                expected,
                checkoutService.validateCheckout(1L));
    }
}