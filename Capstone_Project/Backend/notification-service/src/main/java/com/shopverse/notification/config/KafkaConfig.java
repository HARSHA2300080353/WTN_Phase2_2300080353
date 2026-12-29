package com.shopverse.notification.config;

import com.shopverse.notification.exception.InvalidNotificationEventException;

import org.apache.kafka.common.TopicPartition;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;

import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(

            KafkaTemplate<Object, Object> kafkaTemplate,

            @Value("${app.kafka.notification-dlt-topic}") String deadLetterTopic) {

        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(

                kafkaTemplate,

                (record, exception) -> new TopicPartition(
                        deadLetterTopic,
                        record.partition()));

        recoverer.setFailIfSendResultIsError(true);

        FixedBackOff backOff = new FixedBackOff(
                2000L,
                2L);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer,
                backOff);

        errorHandler.addNotRetryableExceptions(
                InvalidNotificationEventException.class);

        return errorHandler;
    }
}