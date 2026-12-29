package com.shopverse.cart.service;

import com.shopverse.cart.client.InventoryClient;
import com.shopverse.cart.client.ProductClient;
import com.shopverse.cart.dto.*;
import com.shopverse.cart.entity.Wishlist;
import com.shopverse.cart.entity.WishlistItem;
import com.shopverse.cart.repository.WishlistRepository;
import com.shopverse.cart.repository.WishlistItemRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final CartService cartService;

    public WishlistService(
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository,
            ProductClient productClient,
            InventoryClient inventoryClient,
            CartService cartService) {

        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
        this.cartService = cartService;
    }

    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(Long userId) {

        return wishlistRepository.findByUserId(userId)
                .map(this::buildWishlistResponse)
                .orElseGet(() -> new WishlistResponse(
                        null,
                        userId,
                        List.of(),
                        0,
                        null,
                        null));
    }

    public WishlistResponse addItem(
            Long userId,
            AddWishlistItemRequest request) {

        productClient.getProduct(request.productId());

        Wishlist wishlist = getOrCreateWishlist(userId);

        if (wishlistItemRepository
                .existsByWishlist_IdAndProductId(
                        wishlist.getId(),
                        request.productId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product already exists in wishlist");
        }

        WishlistItem item = new WishlistItem();

        item.setWishlist(wishlist);
        item.setProductId(request.productId());

        wishlistItemRepository.saveAndFlush(item);

        touchWishlist(wishlist);

        return buildWishlistResponse(wishlist);
    }

    public void removeItem(
            Long userId,
            Long itemId) {

        Wishlist wishlist = getExistingWishlistForUpdate(userId);

        WishlistItem item = wishlistItemRepository
                .findByIdAndWishlist_UserId(
                        itemId,
                        userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Wishlist item not found"));

        wishlistItemRepository.delete(item);
        wishlistItemRepository.flush();

        touchWishlist(wishlist);
    }

    public void clearWishlist(Long userId) {

        wishlistRepository
                .findByUserIdForUpdate(userId)
                .ifPresent(wishlist -> {

                    wishlistItemRepository
                            .deleteAllByWishlist_Id(
                                    wishlist.getId());

                    wishlistItemRepository.flush();

                    touchWishlist(wishlist);
                });
    }

    public CartResponse moveToCart(
            Long userId,
            Long itemId,
            MoveToCartRequest request) {

        Wishlist wishlist = getExistingWishlistForUpdate(userId);

        WishlistItem item = wishlistItemRepository
                .findByIdAndWishlist_UserId(
                        itemId,
                        userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Wishlist item not found"));

        AddCartItemRequest cartRequest = new AddCartItemRequest(
                item.getProductId(),
                request.quantity());

        CartResponse cartResponse = cartService.addItem(
                userId,
                cartRequest);

        wishlistItemRepository.delete(item);
        wishlistItemRepository.flush();

        touchWishlist(wishlist);

        return cartResponse;
    }

    private Wishlist getOrCreateWishlist(Long userId) {

        return wishlistRepository
                .findByUserIdForUpdate(userId)
                .orElseGet(() -> {

                    Wishlist wishlist = new Wishlist();

                    wishlist.setUserId(userId);

                    return wishlistRepository
                            .saveAndFlush(wishlist);
                });
    }

    private Wishlist getExistingWishlistForUpdate(
            Long userId) {

        return wishlistRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Wishlist not found"));
    }

    private void touchWishlist(Wishlist wishlist) {

        wishlist.setUpdatedAt(LocalDateTime.now());

        wishlistRepository.saveAndFlush(wishlist);
    }

    private WishlistResponse buildWishlistResponse(
            Wishlist wishlist) {

        List<WishlistItemResponse> items = wishlistItemRepository
                .findAllByWishlist_IdOrderByIdAsc(
                        wishlist.getId())
                .stream()
                .map(this::buildItemResponse)
                .toList();

        return new WishlistResponse(
                wishlist.getId(),
                wishlist.getUserId(),
                items,
                items.size(),
                wishlist.getCreatedAt(),
                wishlist.getUpdatedAt());
    }

    private WishlistItemResponse buildItemResponse(
            WishlistItem item) {

        try {

            ProductInfo product = productClient.getProduct(
                    item.getProductId());

            AvailabilityResponse availability = inventoryClient.checkAvailability(
                    item.getProductId(),
                    1);

            return new WishlistItemResponse(
                    item.getId(),
                    product.id(),
                    product.sku(),
                    product.name(),
                    product.brand(),
                    product.imageUrl(),
                    product.price(),
                    availability.availableQuantity(),
                    availability.available(),
                    product.active(),
                    item.getCreatedAt());

        } catch (ResponseStatusException ex) {

            if (ex.getStatusCode().value() != 404) {
                throw ex;
            }

            return new WishlistItemResponse(
                    item.getId(),
                    item.getProductId(),
                    null,
                    "Unavailable product",
                    null,
                    null,
                    null,
                    0,
                    false,
                    false,
                    item.getCreatedAt());
        }
    }
}