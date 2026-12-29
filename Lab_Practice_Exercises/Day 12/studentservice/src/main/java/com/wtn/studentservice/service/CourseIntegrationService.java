
package com.wtn.studentservice.service;

import com.wtn.studentservice.client.CourseClient;
import com.wtn.studentservice.dto.CourseDTO;
import com.wtn.studentservice.dto.CourseResponseDTO;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CourseIntegrationService {

    private final CourseClient courseClient;
    private final CircuitBreaker circuitBreaker;

    public CourseIntegrationService(
            CourseClient courseClient,
            CircuitBreakerRegistry registry) {

        this.courseClient = courseClient;
        this.circuitBreaker =
                registry.circuitBreaker("courseService");

        this.circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        System.out.println(
                                "Circuit Breaker State Changed: "
                                        + event.getStateTransition()));
    }

    public CourseResponseDTO getCourses() {

        try {

            List<CourseDTO> courses =
                    circuitBreaker.executeSupplier(
                            courseClient::getAllCourses);

            return new CourseResponseDTO(
                    "SUCCESS",
                    "Course Service is available",
                    circuitBreaker.getState().name(),
                    courses
            );

        } catch (RuntimeException exception) {

            return fallbackCourses(exception);
        }
    }

    public CourseResponseDTO fallbackCourses(
            Throwable exception) {

        String message;

        if (exception instanceof CallNotPermittedException) {

            message =
                    "Circuit breaker is OPEN. "
                            + "Course Service request blocked.";

        } else {

            message =
                    "Course Service is temporarily unavailable. "
                            + "Fallback response returned.";
        }

        return new CourseResponseDTO(
                "FALLBACK",
                message,
                circuitBreaker.getState().name(),
                List.of()
        );
    }

    public Map<String, Object> getCircuitBreakerState() {

        CircuitBreaker.Metrics metrics =
                circuitBreaker.getMetrics();

        return Map.of(
                "circuitBreaker", "courseService",
                "state", circuitBreaker.getState().name(),
                "failureRate", metrics.getFailureRate(),
                "successfulCalls",
                metrics.getNumberOfSuccessfulCalls(),
                "failedCalls",
                metrics.getNumberOfFailedCalls(),
                "bufferedCalls",
                metrics.getNumberOfBufferedCalls(),
                "notPermittedCalls",
                metrics.getNumberOfNotPermittedCalls()
        );
    }
}
