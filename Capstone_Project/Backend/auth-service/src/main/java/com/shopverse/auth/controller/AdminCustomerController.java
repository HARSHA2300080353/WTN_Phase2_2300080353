package com.shopverse.auth.controller;

import com.shopverse.auth.dto.CustomerResponse;
import com.shopverse.auth.dto.CustomerPageResponse;
import com.shopverse.auth.entity.User;
import com.shopverse.auth.entity.Role;
import com.shopverse.auth.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/admin/customers")
public class AdminCustomerController {

    private final UserRepository userRepository;

    public AdminCustomerController(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @GetMapping
    public CustomerPageResponse getCustomers(

            @RequestParam(name = "keyword", defaultValue = "") String keyword,

            @RequestParam(name = "page", defaultValue = "0") int page,

            @RequestParam(name = "size", defaultValue = "10") int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, 100));

        PageRequest pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"));

        Page<CustomerResponse> result = userRepository
                .searchCustomers(
                        Role.CUSTOMER,
                        keyword.trim(),
                        pageable)
                .map(this::toResponse);

        return new CustomerPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @GetMapping("/count")
    public Map<String, Long> getCustomerCount() {

        return Map.of(
                "totalCustomers",
                userRepository.countByRole(Role.CUSTOMER));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CustomerResponse> getCustomer(

            @PathVariable("userId") Long userId) {

        return userRepository
                .findByIdAndRole(userId, Role.CUSTOMER)
                .map(user -> ResponseEntity.ok(toResponse(user)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private CustomerResponse toResponse(User user) {

        return new CustomerResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt());
    }
}