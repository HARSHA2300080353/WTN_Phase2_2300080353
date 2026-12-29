package com.shopverse.notification.controller;

import com.shopverse.notification.dto.NotificationPageResponse;
import com.shopverse.notification.entity.NotificationType;
import com.shopverse.notification.service.NotificationService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications/admin")
public class AdminNotificationController {

    private final NotificationService notificationService;

    public AdminNotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationPageResponse getAllNotifications(

            @RequestParam(name = "userId", required = false) Long userId,

            @RequestParam(name = "orderId", required = false) Long orderId,

            @RequestParam(name = "type", required = false) NotificationType type,

            @RequestParam(name = "readStatus", required = false) Boolean readStatus,

            @RequestParam(name = "page", defaultValue = "0") int page,

            @RequestParam(name = "size", defaultValue = "10") int size) {

        return notificationService.getFilteredAdminNotifications(
                userId,
                orderId,
                type,
                readStatus,
                page,
                size);
    }
}