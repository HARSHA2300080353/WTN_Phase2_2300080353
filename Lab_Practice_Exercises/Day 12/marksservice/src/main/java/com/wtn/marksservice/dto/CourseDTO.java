package com.wtn.marksservice.dto;

public record CourseDTO(
        int courseId,
        String courseName,
        String department,
        int credits
) {
}