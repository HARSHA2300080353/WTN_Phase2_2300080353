package com.shopverse.auth.dto;

import java.time.LocalDateTime;

public record CustomerResponse(

        Long id,

        String name,

        String email,

        String role,

        LocalDateTime createdAt

) {
}