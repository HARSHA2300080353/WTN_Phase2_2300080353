package com.shopverse.user.dto;

import java.time.LocalDateTime;

public record ProfileResponse(
        Long userId,
        String name,
        String email,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}