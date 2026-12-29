package com.shopverse.payment.event;

import java.time.Instant;

public record NotificationEvent(

                String eventId,

                Long userId,

                Long orderId,

                String type,

                String title,

                String message,

                Instant occurredAt

) {
}