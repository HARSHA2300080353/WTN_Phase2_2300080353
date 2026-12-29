package com.shopverse.user.controller;

import com.shopverse.user.dto.ProfileResponse;
import com.shopverse.user.dto.AddressResponse;

import com.shopverse.user.entity.UserProfile;
import com.shopverse.user.entity.Address;

import com.shopverse.user.repository.UserProfileRepository;
import com.shopverse.user.repository.AddressRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/admin/customers")
public class AdminCustomerProfileController {

    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;

    public AdminCustomerProfileController(
            UserProfileRepository profileRepository,
            AddressRepository addressRepository) {

        this.profileRepository = profileRepository;
        this.addressRepository = addressRepository;
    }

    @GetMapping("/{userId}/profile")
    public ResponseEntity<ProfileResponse> getCustomerProfile(

            @PathVariable("userId") Long userId) {

        return profileRepository.findById(userId)
                .map(profile -> ResponseEntity.ok(
                        toProfileResponse(profile)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}/addresses")
    public List<AddressResponse> getCustomerAddresses(

            @PathVariable("userId") Long userId) {

        return addressRepository
                .findAllByUserIdOrderByIdAsc(userId)
                .stream()
                .map(this::toAddressResponse)
                .toList();
    }

    private ProfileResponse toProfileResponse(
            UserProfile profile) {

        return new ProfileResponse(
                profile.getUserId(),
                profile.getName(),
                profile.getEmail(),
                profile.getPhone(),
                profile.getCreatedAt(),
                profile.getUpdatedAt());
    }

    private AddressResponse toAddressResponse(
            Address address) {

        return new AddressResponse(
                address.getId(),
                address.getUserId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType(),
                address.isDefaultAddress());
    }
}