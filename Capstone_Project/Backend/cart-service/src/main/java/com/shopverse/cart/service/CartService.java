package com.shopverse.cart.service;

import com.shopverse.cart.client.InventoryClient;
import com.shopverse.cart.client.ProductClient;
import com.shopverse.cart.dto.*;
import com.shopverse.cart.entity.Cart;
import com.shopverse.cart.entity.CartItem;
import com.shopverse.cart.repository.CartRepository;
import com.shopverse.cart.repository.CartItemRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductClient productClient,
            InventoryClient inventoryClient) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .map(this::buildCartResponse)
                .orElseGet(() -> new CartResponse(
                        null,
                        userId,
                        List.of(),
                        0,
                        0,
                        BigDecimal.ZERO,
                        false,
                        null,
                        null));
    }

    public CartResponse addItem(
            Long userId,
            AddCartItemRequest request) {

        validateQuantity(request.quantity());

        productClient.getProduct(request.productId());

        Cart cart = getOrCreateCart(userId);

        CartItem item = cartItemRepository
                .findByCart_IdAndProductId(
                        cart.getId(),
                        request.productId())
                .orElseGet(() -> {

                    CartItem newItem = new CartItem();

                    newItem.setCart(cart);
                    newItem.setProductId(request.productId());
                    newItem.setQuantity(0);

                    return newItem;
                });

        int newQuantity = item.getQuantity() + request.quantity();

        validateQuantity(newQuantity);

        validateStock(
                request.productId(),
                newQuantity);

        item.setQuantity(newQuantity);

        cartItemRepository.saveAndFlush(item);

        touchCart(cart);

        return buildCartResponse(cart);
    }

    public CartResponse updateItem(
            Long userId,
            Long itemId,
            UpdateCartItemRequest request) {

        validateQuantity(request.quantity());

        Cart cart = getExistingCartForUpdate(userId);

        CartItem item = cartItemRepository
                .findByIdAndCart_UserId(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"));

        productClient.getProduct(item.getProductId());

        validateStock(
                item.getProductId(),
                request.quantity());

        item.setQuantity(request.quantity());

        cartItemRepository.saveAndFlush(item);

        touchCart(cart);

        return buildCartResponse(cart);
    }

    public void removeItem(
            Long userId,
            Long itemId) {

        Cart cart = getExistingCartForUpdate(userId);

        CartItem item = cartItemRepository
                .findByIdAndCart_UserId(itemId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"));

        cartItemRepository.delete(item);
        cartItemRepository.flush();

        touchCart(cart);
    }

    public void clearCart(Long userId) {

        cartRepository.findByUserIdForUpdate(userId)
                .ifPresent(cart -> {

                    cartItemRepository
                            .deleteAllByCart_Id(cart.getId());

                    cartItemRepository.flush();

                    touchCart(cart);
                });
    }

    private Cart getOrCreateCart(Long userId) {

        return cartRepository
                .findByUserIdForUpdate(userId)
                .orElseGet(() -> {

                    Cart cart = new Cart();

                    cart.setUserId(userId);

                    return cartRepository.saveAndFlush(cart);
                });
    }

    private Cart getExistingCartForUpdate(Long userId) {

        return cartRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shopping cart not found"));
    }

    private void validateQuantity(int quantity) {

        if (quantity < 1 || quantity > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cart quantity must be between 1 and 100");
        }
    }

    private void validateStock(
            Long productId,
            int quantity) {

        AvailabilityResponse availability = inventoryClient.checkAvailability(
                productId,
                quantity);

        if (!availability.available()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock. Available quantity: "
                            + availability.availableQuantity());
        }
    }

    private void touchCart(Cart cart) {

        cart.setUpdatedAt(LocalDateTime.now());

        cartRepository.saveAndFlush(cart);
    }

    private CartResponse buildCartResponse(Cart cart) {

        List<CartItemResponse> items = cartItemRepository
                .findAllByCart_IdOrderByIdAsc(
                        cart.getId())
                .stream()
                .map(this::buildItemResponse)
                .toList();

        int totalQuantity = items.stream()
                .mapToInt(CartItemResponse::quantity)
                .sum();

        BigDecimal totalAmount = items.stream()
                .map(CartItemResponse::subtotal)
                .filter(value -> value != null)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add);

        boolean checkoutEligible = !items.isEmpty()
                && items.stream().allMatch(
                        item -> item.active()
                                && item.available()
                                && item.unitPrice() != null);

        return new CartResponse(
                cart.getId(),
                cart.getUserId(),
                items,
                items.size(),
                totalQuantity,
                totalAmount,
                checkoutEligible,
                cart.getCreatedAt(),
                cart.getUpdatedAt());
    }

    private CartItemResponse buildItemResponse(
            CartItem item) {

        try {

            ProductInfo product = productClient.getProduct(
                    item.getProductId());

            AvailabilityResponse availability = inventoryClient.checkAvailability(
                    item.getProductId(),
                    item.getQuantity());

            BigDecimal subtotal = product.price().multiply(
                    BigDecimal.valueOf(
                            item.getQuantity()));

            return new CartItemResponse(
                    item.getId(),
                    product.id(),
                    product.sku(),
                    product.name(),
                    product.brand(),
                    product.imageUrl(),
                    product.price(),
                    item.getQuantity(),
                    subtotal,
                    availability.availableQuantity(),
                    availability.available(),
                    product.active(),
                    availability.message(),
                    item.getCreatedAt(),
                    item.getUpdatedAt());

        } catch (ResponseStatusException ex) {

            if (ex.getStatusCode().value() != 404) {
                throw ex;
            }

            return new CartItemResponse(
                    item.getId(),
                    item.getProductId(),
                    null,
                    "Unavailable product",
                    null,
                    null,
                    null,
                    item.getQuantity(),
                    null,
                    0,
                    false,
                    false,
                    "Product no longer exists or is inactive",
                    item.getCreatedAt(),
                    item.getUpdatedAt());
        }
    }
}