package com.shopverse.payment.repository;

import com.shopverse.payment.entity.NotificationOutbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Repository
public interface NotificationOutboxRepository
                extends JpaRepository<NotificationOutbox, String> {

        List<NotificationOutbox> findTop50ByPublishedAtIsNullOrderByCreatedAtAscEventIdAsc();

        @Transactional
        @Modifying
        @Query(value = """
                        INSERT INTO notification_outbox
                        (
                            event_id,
                            message_key,
                            payload,
                            created_at
                        )
                        VALUES
                        (
                            :eventId,
                            :messageKey,
                            :payload,
                            :createdAt
                        )
                        ON DUPLICATE KEY UPDATE
                            event_id = event_id
                        """, nativeQuery = true)
        int enqueueEvent(

                        @Param("eventId") String eventId,

                        @Param("messageKey") String messageKey,

                        @Param("payload") String payload,

                        @Param("createdAt") Instant createdAt);

        @Transactional
        @Modifying
        @Query("""
                        UPDATE NotificationOutbox n
                        SET n.publishedAt = :publishedAt
                        WHERE n.eventId = :eventId
                        AND n.publishedAt IS NULL
                        """)
        int markAsPublished(

                        @Param("eventId") String eventId,

                        @Param("publishedAt") Instant publishedAt);
}