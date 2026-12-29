package com.shopverse.delivery.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@Component
public class ResilientClientCalls {

    private static final Logger log = LoggerFactory.getLogger(ResilientClientCalls.class);

    private final CircuitBreakerFactory<?, ?> factory;

    private final ConcurrentMap<String, CircuitBreaker> breakers = new ConcurrentHashMap<>();

    public ResilientClientCalls(
            CircuitBreakerFactory<?, ?> factory) {

        this.factory = factory;
    }

    public <T> T execute(
            String name,
            Supplier<T> operation) {

        CircuitBreaker breaker = breakers.computeIfAbsent(name, factory::create);

        return breaker.run(operation, error -> {

            if (error instanceof ResponseStatusException ex) {
                throw ex;
            }

            if (error instanceof CallNotPermittedException) {

                log.warn("Circuit breaker is OPEN: {}", name);

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Service temporarily unavailable. Please try again later.");
            }

            if (error instanceof RuntimeException ex) {
                throw ex;
            }

            if (error instanceof Error fatalError) {
                throw fatalError;
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service communication failed",
                    error);
        });
    }
}