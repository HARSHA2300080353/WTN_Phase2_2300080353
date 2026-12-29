package com.shopverse.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileRequest(

        @NotBlank(message = "Name is required") @Size(max = 100) String name,

        @NotBlank(message = "Phone number is required") @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number") String phone

) {
}