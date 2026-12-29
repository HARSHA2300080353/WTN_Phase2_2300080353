package lab.students;

import java.time.Duration;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import io.github.resilience4j.circuitbreaker.*;

@RestController
@RequestMapping("/api/students")
public class CourseLookup {
    private final RestTemplate client;
    private final CircuitBreaker breaker = CircuitBreaker.of("catalog",
        CircuitBreakerConfig.custom().slidingWindowSize(4).minimumNumberOfCalls(2)
            .failureRateThreshold(50).waitDurationInOpenState(Duration.ofSeconds(15))
            .permittedNumberOfCallsInHalfOpenState(2)
            .automaticTransitionFromOpenToHalfOpenEnabled(true).build());

    public CourseLookup(RestTemplate client) { this.client = client; }

    @GetMapping("/catalog")
    public Map<String,Object> catalog() {
        try {
            Object data = breaker.executeSupplier(() ->
                client.getForObject("http://courses/api/courses", Object.class));
            return Map.of("available",true,"courses",data,"state",breaker.getState().name());
        } catch (RuntimeException unavailable) {
            return fallback();
        }
    }

    private Map<String,Object> fallback() {
        return Map.of("available",false,"courses",List.of(),"state",breaker.getState().name(),
                      "message","Course service temporarily unavailable");
    }

    @GetMapping("/circuit")
    public String state() { return breaker.getState().name(); }
}
