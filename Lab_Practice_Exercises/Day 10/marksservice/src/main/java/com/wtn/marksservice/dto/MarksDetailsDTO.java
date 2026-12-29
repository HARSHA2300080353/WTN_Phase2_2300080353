package com.wtn.marksservice.dto;

public record MarksDetailsDTO(
        int marksId,
        double score,
        StudentDTO student,
        CourseDTO course
) {
}