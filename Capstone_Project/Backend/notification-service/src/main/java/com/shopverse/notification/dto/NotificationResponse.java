package com.shopverse.notification.dto;

import com.shopverse.notification.entity.NotificationType;

import java.time.Instant;

public record NotificationResponse(

        Long id,

        Long userId,

        Long orderId,

        NotificationType type,

        String title,

        String message,

        boolean read,

        Instant occurredAt,

        Instant createdAt,

        Instant readAt

) {
}