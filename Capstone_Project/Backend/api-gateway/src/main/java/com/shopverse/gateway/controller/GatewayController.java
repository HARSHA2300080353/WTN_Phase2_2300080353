package com.shopverse.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GatewayController {

    @GetMapping("/")
    public Map<String, Object> welcome() {

        return Map.of(
                "application", "ShopVerse",
                "service", "API Gateway",
                "version", "1.0.0",
                "status", "RUNNING",
                "message", "Welcome to ShopVerse API Gateway");
    }

    @GetMapping("/api/gateway/status")
    public Map<String, Object> status() {

        return Map.of(
                "service", "api-gateway",
                "status", "UP",
                "port", 8080);
    }
}
