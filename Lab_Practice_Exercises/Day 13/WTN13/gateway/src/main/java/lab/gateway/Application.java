package lab.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;

@SpringBootApplication

public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
    @org.springframework.context.annotation.Bean
    RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("students", r -> r.path("/api/students", "/api/students/**").uri("lb://students"))
            .route("courses", r -> r.path("/api/courses", "/api/courses/**").uri("lb://courses"))
            .route("marks", r -> r.path("/api/marks", "/api/marks/**").uri("lb://marks"))
            .build();
    }
}
