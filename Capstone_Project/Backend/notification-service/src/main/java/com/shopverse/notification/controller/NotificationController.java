package com.shopverse.notification.controller;

import com.shopverse.notification.dto.*;
import com.shopverse.notification.service.NotificationService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // Public service status

    @GetMapping("/status")
    public Map<String, Object> status() {

        return Map.of(

                "application", "ShopVerse",

                "service", "notification-service",

                "status", "UP",

                "port", 8089);
    }

    // Get customer notifications

    @GetMapping
    public NotificationPageResponse getMyNotifications(

            @AuthenticationPrincipal AuthUser user,

            @RequestParam(name = "unreadOnly", defaultValue = "false") boolean unreadOnly,

            @RequestParam(name = "page", defaultValue = "0") int page,

            @RequestParam(name = "size", defaultValue = "10") int size) {

        return notificationService.getMyNotifications(

                user.id(),

                unreadOnly,

                page,

                size);
    }

    // Get individual notification

    @GetMapping("/{notificationId}")
    public NotificationResponse getNotification(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable("notificationId") Long notificationId) {

        return notificationService.getNotification(

                user.id(),

                notificationId);
    }

    // Count unread notifications

    @GetMapping("/unread-count")
    public UnreadCountResponse getUnreadCount(

            @AuthenticationPrincipal AuthUser user) {

        return notificationService.getUnreadCount(
                user.id());
    }

    // Mark notification as read

    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable("notificationId") Long notificationId) {

        return notificationService.markAsRead(

                user.id(),

                notificationId);
    }

    // Mark all notifications as read

    @PatchMapping("/read-all")
    public MessageResponse markAllAsRead(

            @AuthenticationPrincipal AuthUser user) {

        return notificationService.markAllAsRead(
                user.id());
    }

    // Delete notification

    @DeleteMapping("/{notificationId}")
    public MessageResponse deleteNotification(

            @AuthenticationPrincipal AuthUser user,

            @PathVariable("notificationId") Long notificationId) {

        return notificationService.deleteNotification(

                user.id(),

                notificationId);
    }
}