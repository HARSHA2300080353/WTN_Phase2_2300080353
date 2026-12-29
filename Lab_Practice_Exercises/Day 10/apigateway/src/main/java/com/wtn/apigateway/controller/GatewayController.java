package com.wtn.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GatewayController {

    @GetMapping("/")
    public Map<String, String> gatewayStatus() {

        return Map.of(
                "application", "Spring Cloud API Gateway",
                "status", "Running",
                "port", "8080"
        );
    }
}