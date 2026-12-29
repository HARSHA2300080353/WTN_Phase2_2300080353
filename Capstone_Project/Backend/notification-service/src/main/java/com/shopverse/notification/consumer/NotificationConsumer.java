package com.shopverse.notification.consumer;

import com.shopverse.notification.event.NotificationEvent;
import com.shopverse.notification.exception.InvalidNotificationEventException;
import com.shopverse.notification.service.NotificationService;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumer.class);

    private final JsonMapper jsonMapper;

    private final NotificationService notificationService;

    public NotificationConsumer(
            JsonMapper jsonMapper,
            NotificationService notificationService) {

        this.jsonMapper = jsonMapper;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${app.kafka.notification-topic}")
    public void consumeNotification(
            ConsumerRecord<String, String> record) {

        logger.info(
                "Notification event received. Topic: {}, Partition: {}, Offset: {}",
                record.topic(),
                record.partition(),
                record.offset());

        String message = record.value();

        if (message == null || message.isBlank()) {

            throw new InvalidNotificationEventException(
                    "Kafka notification message is empty");
        }

        NotificationEvent event;

        try {

            event = jsonMapper.readValue(
                    message,
                    NotificationEvent.class);

        } catch (JacksonException e) {

            throw new InvalidNotificationEventException(
                    "Invalid notification JSON", e);
        }

        notificationService.processNotificationEvent(event);
    }
}