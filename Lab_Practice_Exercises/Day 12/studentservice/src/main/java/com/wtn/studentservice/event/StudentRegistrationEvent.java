package com.wtn.studentservice.event;

public record StudentRegistrationEvent(

        String eventId,
        String eventType,
        int studentId,
        String studentName,
        String department,
        String email,
        String timestamp

) {
}