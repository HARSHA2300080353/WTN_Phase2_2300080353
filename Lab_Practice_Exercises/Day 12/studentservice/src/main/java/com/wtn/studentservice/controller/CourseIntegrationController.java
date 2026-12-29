package com.wtn.studentservice.controller;

import com.wtn.studentservice.dto.CourseResponseDTO;
import com.wtn.studentservice.service.CourseIntegrationService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/students")
public class CourseIntegrationController {

    private final CourseIntegrationService service;

    public CourseIntegrationController(
            CourseIntegrationService service) {

        this.service = service;
    }

    @GetMapping("/courses")
    public CourseResponseDTO getCourses() {

        return service.getCourses();
    }

    @GetMapping("/circuit-breaker/state")
    public Map<String, Object> getState() {

        return service.getCircuitBreakerState();
    }
}