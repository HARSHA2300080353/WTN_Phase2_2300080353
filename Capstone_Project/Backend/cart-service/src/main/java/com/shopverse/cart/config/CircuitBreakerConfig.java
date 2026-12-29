package com.shopverse.cart.config;

import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ResponseStatusException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

@Configuration
public class CircuitBreakerConfig {

    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerConfig.class);

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> circuitBreakerCustomizer() {

        return factory -> {

            factory.configureDefault(
                    id -> new Resilience4JConfigBuilder(id)

                            .circuitBreakerConfig(
                                    io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.custom()

                                            .slidingWindowSize(10)
                                            .minimumNumberOfCalls(5)
                                            .failureRateThreshold(50)

                                            .waitDurationInOpenState(
                                                    Duration.ofSeconds(15))

                                            .permittedNumberOfCallsInHalfOpenState(3)

                                            .ignoreException(error -> error instanceof ResponseStatusException ex
                                                    && ex.getStatusCode()
                                                            .is4xxClientError()
                                                    && ex.getStatusCode()
                                                            .value() != 429)

                                            .build())

                            .build());

            factory.addCircuitBreakerCustomizer(
                    circuitBreaker -> circuitBreaker.getEventPublisher()
                            .onStateTransition(event -> log.info(
                                    "Circuit breaker {}: {}",
                                    event.getCircuitBreakerName(),
                                    event.getStateTransition())),
                    "cart-product-read",
                    "cart-inventory-read");
        };
    }
}