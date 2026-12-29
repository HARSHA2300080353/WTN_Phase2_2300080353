package com.shopverse.notification.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public record AuthUser(

        @JsonAlias("userId") Long id,

        String name,

        String email,

        String role

) {
}