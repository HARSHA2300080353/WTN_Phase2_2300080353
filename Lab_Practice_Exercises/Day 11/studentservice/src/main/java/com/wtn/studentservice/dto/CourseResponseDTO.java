package com.wtn.studentservice.dto;

import java.util.List;

public record CourseResponseDTO(
        String status,
        String message,
        String circuitBreakerState,
        List<CourseDTO> courses
) {
}