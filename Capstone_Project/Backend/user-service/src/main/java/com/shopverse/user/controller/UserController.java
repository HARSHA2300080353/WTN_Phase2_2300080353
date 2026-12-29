package com.shopverse.user.controller;

import com.shopverse.user.dto.*;
import com.shopverse.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {

        return Map.of(
                "application", "ShopVerse",
                "service", "user-service",
                "status", "UP",
                "port", 8082);
    }

    @PostMapping("/profile")
    public ResponseEntity<ProfileResponse> createProfile(

            @AuthenticationPrincipal AuthUser user,

            @Valid @RequestBody ProfileRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createProfile(user, request));
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile(
            @AuthenticationPrincipal AuthUser user) {

        return userService.getProfile(user);
    }

    @PutMapping("/profile")
    public ProfileResponse updateProfile(

            @AuthenticationPrincipal AuthUser user,

            @Valid @RequestBody ProfileRequest request) {

        return userService.updateProfile(user, request);
    }

    @PostMapping("/addresses")
    public ResponseEntity<AddressResponse> addAddress(

            @AuthenticationPrincipal AuthUser user,

            @Valid @RequestBody AddressRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.addAddress(user, request));
    }

    @GetMapping("/addresses")
    public List<AddressResponse> getAddresses(
            @AuthenticationPrincipal AuthUser user) {

        return userService.getAddresses(user);
    }

    @PutMapping("/addresses/{id}")
    public AddressResponse updateAddress(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable("id") Long id,

            @Valid @RequestBody AddressRequest request) {

        return userService.updateAddress(user, id, request);
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<Void> deleteAddress(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable("id") Long id) {

        userService.deleteAddress(user, id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/addresses/{id}/default")
    public AddressResponse setDefaultAddress(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable("id") Long id) {

        return userService.setDefaultAddress(user, id);
    }
}