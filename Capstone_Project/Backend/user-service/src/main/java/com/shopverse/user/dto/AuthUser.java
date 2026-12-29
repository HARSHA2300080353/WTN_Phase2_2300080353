package com.shopverse.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthUser(
        @JsonProperty("userId") Long id,
        String name,
        String email,
        String role) {
}