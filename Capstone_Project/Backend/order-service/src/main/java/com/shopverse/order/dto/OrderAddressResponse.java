package com.shopverse.order.dto;

public record OrderAddressResponse(
        Long id,
        Long sourceAddressId,
        String fullName,
        String phone,
        String addressLine,
        String city,
        String state,
        String postalCode,
        String country,
        String addressType) {
}