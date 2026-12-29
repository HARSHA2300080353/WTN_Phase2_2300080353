
package com.wtn.marksservice.kafka;

import com.wtn.marksservice.event.StudentRegistrationEvent;

import tools.jackson.databind.ObjectMapper;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class StudentEventConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(StudentEventConsumer.class);

    private final ObjectMapper objectMapper;

    public StudentEventConsumer(ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.student-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeStudentRegistrationEvent(
            ConsumerRecord<String, String> record) {

        try {

            StudentRegistrationEvent event =
                    objectMapper.readValue(
                            record.value(),
                            StudentRegistrationEvent.class
                    );

            if (!"STUDENT_REGISTERED".equals(event.eventType())) {

                logger.warn("Unsupported event type: {}",
                        event.eventType());

                return;
            }

            logger.info(
                    "========================================");

            logger.info(
                    "STUDENT REGISTRATION EVENT RECEIVED");

            logger.info(
                    "========================================");

            logger.info("Consumer: Marks Service");

            logger.info("Topic: {}", record.topic());

            logger.info("Partition: {}", record.partition());

            logger.info("Offset: {}", record.offset());

            logger.info("Message Key: {}", record.key());

            logger.info("Event ID: {}", event.eventId());

            logger.info("Event Type: {}", event.eventType());

            logger.info("Student ID: {}", event.studentId());

            logger.info("Student Name: {}", event.studentName());

            logger.info("Department: {}", event.department());

            logger.info("Email: {}", event.email());

            logger.info("Timestamp: {}", event.timestamp());

            logger.info(
                    "Student registration event processed successfully");

            logger.info(
                    "========================================");

        } catch (Exception exception) {

            logger.error(
                    "Failed to process student registration event",
                    exception
            );

            throw new IllegalStateException(
                    "Kafka event processing failed",
                    exception
            );
        }
    }
}
