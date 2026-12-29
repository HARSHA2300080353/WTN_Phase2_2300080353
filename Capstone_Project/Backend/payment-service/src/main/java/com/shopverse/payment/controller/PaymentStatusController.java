package com.shopverse.payment.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentStatusController {

    @GetMapping("/status")
    public Map<String, String> status() {

        return Map.of(

                "service", "payment-service",

                "status", "UP",

                "paymentMode", "TEST");
    }
}