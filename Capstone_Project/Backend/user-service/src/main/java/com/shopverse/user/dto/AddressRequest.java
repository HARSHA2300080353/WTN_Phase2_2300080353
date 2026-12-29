package com.shopverse.user.dto;

import jakarta.validation.constraints.*;

public record AddressRequest(

        @NotBlank @Size(max = 100) String fullName,

        @NotBlank @Pattern(regexp = "^[+]?[0-9]{10,15}$") String phone,

        @NotBlank @Size(max = 255) String addressLine,

        @NotBlank @Size(max = 100) String city,

        @NotBlank @Size(max = 100) String state,

        @NotBlank @Pattern(regexp = "^[A-Za-z0-9 -]{3,10}$") String postalCode,

        @NotBlank @Size(max = 100) String country,

        @NotBlank @Pattern(regexp = "HOME|WORK|OTHER") String addressType,

        boolean defaultAddress

) {
}