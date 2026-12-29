package com.shopverse.notification.service;

import com.shopverse.notification.entity.NotificationType;
import com.shopverse.notification.dto.*;
import com.shopverse.notification.entity.Notification;
import com.shopverse.notification.event.NotificationEvent;
import com.shopverse.notification.exception.InvalidNotificationEventException;
import com.shopverse.notification.repository.NotificationRepository;

import jakarta.validation.Validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {

        private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

        private final NotificationRepository notificationRepository;

        private final Validator validator;

        public NotificationService(
                        NotificationRepository notificationRepository,
                        Validator validator) {

                this.notificationRepository = notificationRepository;
                this.validator = validator;
        }

        // Create notification from Kafka event

        @Transactional(propagation = Propagation.NOT_SUPPORTED)
        public void processNotificationEvent(
                        NotificationEvent event) {

                if (event == null) {

                        throw new InvalidNotificationEventException(
                                        "Notification event cannot be null");
                }

                if (!validator.validate(event).isEmpty()) {

                        throw new InvalidNotificationEventException(
                                        "Notification event validation failed");
                }

                if (notificationRepository.existsByEventId(
                                event.eventId())) {

                        logger.info(
                                        "Duplicate notification ignored. Event ID: {}",
                                        event.eventId());

                        return;
                }

                Notification notification = new Notification();

                notification.setEventId(event.eventId());

                notification.setUserId(event.userId());

                notification.setOrderId(event.orderId());

                notification.setType(event.type());

                notification.setTitle(event.title());

                notification.setMessage(event.message());

                notification.setOccurredAt(event.occurredAt());

                notification.setCreatedAt(Instant.now());

                notification.setReadAt(null);

                notification.setDeletedAt(null);

                try {

                        notificationRepository.saveAndFlush(notification);

                        logger.info(
                                        "Notification created. Event ID: {}",
                                        event.eventId());

                } catch (DataIntegrityViolationException e) {

                        if (notificationRepository.existsByEventId(
                                        event.eventId())) {

                                logger.info(
                                                "Duplicate notification prevented. Event ID: {}",
                                                event.eventId());

                                return;
                        }

                        throw e;
                }
        }

        // Retrieve customer notifications

        @Transactional(readOnly = true)
        public NotificationPageResponse getMyNotifications(
                        Long userId,
                        boolean unreadOnly,
                        int page,
                        int size) {

                Pageable pageable = createPageable(page, size);

                Page<Notification> notifications;

                if (unreadOnly) {

                        notifications = notificationRepository
                                        .findByUserIdAndReadAtIsNullAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                                                        userId,
                                                        pageable);

                } else {

                        notifications = notificationRepository
                                        .findByUserIdAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                                                        userId,
                                                        pageable);
                }

                return toPageResponse(notifications);
        }

        @Transactional(readOnly = true)
        public NotificationPageResponse getFilteredAdminNotifications(

                        Long userId,

                        Long orderId,

                        NotificationType type,

                        Boolean readStatus,

                        int page,

                        int size) {

                if (userId != null && userId <= 0) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Customer ID must be positive");
                }

                if (orderId != null && orderId <= 0) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Order ID must be positive");
                }

                Pageable pageable = createPageable(page, size);

                Page<Notification> notifications = notificationRepository.findAdminNotifications(
                                userId,
                                orderId,
                                type,
                                readStatus,
                                pageable);

                return toPageResponse(notifications);
        }

        // Retrieve individual notification

        @Transactional(readOnly = true)
        public NotificationResponse getNotification(
                        Long userId,
                        Long notificationId) {

                return toResponse(
                                findOwnedNotification(
                                                userId,
                                                notificationId));
        }

        // Count unread notifications

        @Transactional(readOnly = true)
        public UnreadCountResponse getUnreadCount(
                        Long userId) {

                long count = notificationRepository
                                .countByUserIdAndReadAtIsNullAndDeletedAtIsNull(
                                                userId);

                return new UnreadCountResponse(count);
        }

        // Mark individual notification as read

        @Transactional
        public NotificationResponse markAsRead(
                        Long userId,
                        Long notificationId) {

                notificationRepository.markAsRead(
                                notificationId,
                                userId,
                                Instant.now());

                return toResponse(
                                findOwnedNotification(
                                                userId,
                                                notificationId));
        }

        // Mark all customer notifications as read

        @Transactional
        public MessageResponse markAllAsRead(
                        Long userId) {

                int updated = notificationRepository.markAllAsRead(
                                userId,
                                Instant.now());

                return new MessageResponse(
                                updated + " notification(s) marked as read");
        }

        // Delete individual notification

        @Transactional
        public MessageResponse deleteNotification(
                        Long userId,
                        Long notificationId) {

                int deleted = notificationRepository.softDelete(
                                notificationId,
                                userId,
                                Instant.now());

                if (deleted == 0) {

                        throw new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Notification not found");
                }

                return new MessageResponse(
                                "Notification deleted successfully");
        }

        // Admin retrieves all active notifications

        @Transactional(readOnly = true)
        public NotificationPageResponse getAllNotifications(
                        int page,
                        int size) {

                Pageable pageable = createPageable(page, size);

                Page<Notification> notifications = notificationRepository
                                .findAllByDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                                                pageable);

                return toPageResponse(notifications);
        }

        // Validate notification ownership

        private Notification findOwnedNotification(
                        Long userId,
                        Long notificationId) {

                return notificationRepository
                                .findByIdAndUserIdAndDeletedAtIsNull(
                                                notificationId,
                                                userId)

                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Notification not found"));
        }

        // Validate pagination

        private Pageable createPageable(
                        int page,
                        int size) {

                if (page < 0) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Page must be zero or greater");
                }

                if (size < 1 || size > 100) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Size must be between 1 and 100");
                }

                return PageRequest.of(page, size);
        }

        // Convert database entity to DTO

        private NotificationResponse toResponse(
                        Notification notification) {

                return new NotificationResponse(

                                notification.getId(),

                                notification.getUserId(),

                                notification.getOrderId(),

                                notification.getType(),

                                notification.getTitle(),

                                notification.getMessage(),

                                notification.isRead(),

                                notification.getOccurredAt(),

                                notification.getCreatedAt(),

                                notification.getReadAt());
        }

        // Convert Page to response DTO

        private NotificationPageResponse toPageResponse(
                        Page<Notification> notifications) {

                List<NotificationResponse> content = notifications.getContent()

                                .stream()

                                .map(this::toResponse)

                                .toList();

                return new NotificationPageResponse(

                                content,

                                notifications.getNumber(),

                                notifications.getSize(),

                                notifications.getTotalElements(),

                                notifications.getTotalPages(),

                                notifications.isFirst(),

                                notifications.isLast());
        }
}