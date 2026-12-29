
package com.wtn.studentservice.kafka;

import com.wtn.studentservice.event.StudentRegistrationEvent;

import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudentEventProducer {

    private static final Logger logger =
            LoggerFactory.getLogger(StudentEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topic.student-events}")
    private String topic;

    public StudentEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishStudentRegistrationEvent(
            StudentRegistrationEvent event) {

        try {

            String message =
                    objectMapper.writeValueAsString(event);

            String key =
                    String.valueOf(event.studentId());

            kafkaTemplate.send(topic, key, message)
                    .whenComplete((result, exception) -> {

                        if (exception == null) {

                            logger.info(
                                    "STUDENT REGISTRATION EVENT PUBLISHED");

                            logger.info(
                                    "Topic: {}",
                                    result.getRecordMetadata().topic());

                            logger.info(
                                    "Partition: {}",
                                    result.getRecordMetadata().partition());

                            logger.info(
                                    "Offset: {}",
                                    result.getRecordMetadata().offset());

                            logger.info(
                                    "Event: {}", message);

                        } else {

                            logger.error(
                                    "Kafka event publishing failed",
                                    exception);
                        }
                    });

        } catch (Exception exception) {

            logger.error(
                    "Unable to publish student registration event",
                    exception);
        }
    }
}
