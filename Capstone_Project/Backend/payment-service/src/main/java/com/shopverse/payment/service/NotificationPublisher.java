package com.shopverse.payment.service;

import com.shopverse.payment.entity.NotificationOutbox;
import com.shopverse.payment.event.NotificationEvent;
import com.shopverse.payment.repository.NotificationOutboxRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class NotificationPublisher {

        private static final Logger logger = LoggerFactory.getLogger(NotificationPublisher.class);

        private final KafkaTemplate<Object, Object> kafkaTemplate;
        private final NotificationOutboxRepository outboxRepository;
        private final JsonMapper jsonMapper;
        private final String notificationTopic;

        public NotificationPublisher(
                        KafkaTemplate<Object, Object> kafkaTemplate,
                        NotificationOutboxRepository outboxRepository,
                        JsonMapper jsonMapper,
                        @Value("${app.kafka.notification-topic}") String notificationTopic) {

                this.kafkaTemplate = kafkaTemplate;
                this.outboxRepository = outboxRepository;
                this.jsonMapper = jsonMapper;
                this.notificationTopic = notificationTopic;
        }

        @Transactional
        public void enqueue(
                        String eventId,
                        Long userId,
                        Long orderId,
                        String type,
                        String title,
                        String message) {

                Instant now = Instant.now();

                NotificationEvent event = new NotificationEvent(
                                eventId,
                                userId,
                                orderId,
                                type,
                                title,
                                message,
                                now);

                String payload = jsonMapper.writeValueAsString(event);

                outboxRepository.enqueueEvent(
                                eventId,
                                String.valueOf(userId),
                                payload,
                                now);

                logger.info(
                                "Notification event queued: {}",
                                eventId);
        }

        @Scheduled(fixedDelayString = "${app.kafka.outbox-poll-delay-ms:3000}")
        public void publishPendingEvents() {

                List<NotificationOutbox> pendingEvents = outboxRepository
                                .findTop50ByPublishedAtIsNullOrderByCreatedAtAscEventIdAsc();

                for (NotificationOutbox event : pendingEvents) {

                        try {

                                kafkaTemplate.send(
                                                notificationTopic,
                                                event.getMessageKey(),
                                                event.getPayload()).get(10, TimeUnit.SECONDS);

                                outboxRepository.markAsPublished(
                                                event.getEventId(),
                                                Instant.now());

                                logger.info(
                                                "Notification event published: {}",
                                                event.getEventId());

                        } catch (InterruptedException e) {

                                Thread.currentThread().interrupt();
                                return;

                        } catch (Exception e) {

                                logger.warn(
                                                "Notification event will be retried: {}. Reason: {}",
                                                event.getEventId(),
                                                e.getClass().getSimpleName());

                                break;
                        }
                }
        }
}