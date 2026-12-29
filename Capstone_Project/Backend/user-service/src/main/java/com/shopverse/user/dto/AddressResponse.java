package com.shopverse.user.dto;

public record AddressResponse(
        Long id,
        Long userId,
        String fullName,
        String phone,
        String addressLine,
        String city,
        String state,
        String postalCode,
        String country,
        String addressType,
        boolean defaultAddress) {
}