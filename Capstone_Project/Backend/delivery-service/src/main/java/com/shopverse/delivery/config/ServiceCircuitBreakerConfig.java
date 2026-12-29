package com.shopverse.delivery.config;

import io.github.resilience4j.timelimiter.TimeLimiterConfig;

import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Configuration
public class ServiceCircuitBreakerConfig {

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> serviceCircuitBreakerCustomizer() {

        return factory -> factory.configureDefault(id ->

        new Resilience4JConfigBuilder(id)

                .circuitBreakerConfig(
                        io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.custom()

                                .slidingWindowSize(5)
                                .minimumNumberOfCalls(3)
                                .failureRateThreshold(50)
                                .waitDurationInOpenState(
                                        Duration.ofSeconds(30))
                                .permittedNumberOfCallsInHalfOpenState(2)

                                .ignoreException(error -> error instanceof ResponseStatusException ex
                                        && ex.getStatusCode()
                                                .is4xxClientError())

                                .build())

                .timeLimiterConfig(
                        TimeLimiterConfig.ofDefaults())

                .build());
    }
}
