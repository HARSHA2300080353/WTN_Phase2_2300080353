package com.shopverse.notification.event;

import com.shopverse.notification.entity.NotificationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record NotificationEvent(

        @NotBlank @Size(max = 100) String eventId,

        @NotNull @Positive Long userId,

        @Positive Long orderId,

        @NotNull NotificationType type,

        @NotBlank @Size(max = 200) String title,

        @NotBlank @Size(max = 2000) String message,

        @NotNull Instant occurredAt

) {
}