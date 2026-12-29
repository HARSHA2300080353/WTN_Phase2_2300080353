package com.wtn.studentservice.dto;

public record CourseDTO(
        int courseId,
        String courseName,
        String department,
        int credits
) {
}