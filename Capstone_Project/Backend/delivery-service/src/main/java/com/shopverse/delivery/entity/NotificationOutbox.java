package com.shopverse.delivery.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "notification_outbox", indexes = {
        @Index(name = "idx_outbox_pending", columnList = "published_at, created_at")
})
public class NotificationOutbox {

    @Id
    @Column(name = "event_id", length = 100)
    private String eventId;

    @Column(name = "message_key", nullable = false, length = 100)
    private String messageKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    public NotificationOutbox() {
    }

    public String getEventId() {
        return eventId;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}