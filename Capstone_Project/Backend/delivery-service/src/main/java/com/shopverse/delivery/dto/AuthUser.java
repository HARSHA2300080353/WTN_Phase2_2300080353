package com.shopverse.delivery.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthUser(

        @JsonProperty("userId") Long id,

        String name,

        String email,

        String role

) {
}