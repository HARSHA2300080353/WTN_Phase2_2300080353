package com.shopverse.cart.dto;

import java.time.LocalDateTime;
import java.util.List;

public record WishlistResponse(

        Long wishlistId,

        Long userId,

        List<WishlistItemResponse> items,

        int totalItems,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}