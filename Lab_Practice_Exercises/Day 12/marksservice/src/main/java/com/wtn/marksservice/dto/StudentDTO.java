package com.wtn.marksservice.dto;

public record StudentDTO(
        int studentId,
        String studentName,
        String department,
        String email
) {
}