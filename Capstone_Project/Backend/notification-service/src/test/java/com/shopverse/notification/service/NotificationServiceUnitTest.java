package com.shopverse.notification.service;

import com.shopverse.notification.entity.Notification;
import com.shopverse.notification.event.NotificationEvent;
import com.shopverse.notification.exception.InvalidNotificationEventException;
import com.shopverse.notification.repository.NotificationRepository;
import com.shopverse.notification.dto.UnreadCountResponse;

import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceUnitTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private Validator validator;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void rejectNullNotificationEvent() {

        assertThrows(
                InvalidNotificationEventException.class,
                () -> notificationService
                        .processNotificationEvent(null));

        verifyNoInteractions(notificationRepository);
    }

    @Test
    void createNotificationFromKafkaEvent() {

        NotificationEvent event = mock(NotificationEvent.class);

        when(event.eventId()).thenReturn("test-event-01");

        when(validator.validate(event))
                .thenReturn(Set.of());

        when(notificationRepository.existsByEventId("test-event-01"))
                .thenReturn(false);

        notificationService.processNotificationEvent(event);

        verify(notificationRepository)
                .saveAndFlush(any(Notification.class));
    }

    @Test
    void preventDuplicateKafkaEvent() {

        NotificationEvent event = mock(NotificationEvent.class);

        when(event.eventId()).thenReturn("test-event-01");

        when(validator.validate(event))
                .thenReturn(Set.of());

        when(notificationRepository.existsByEventId("test-event-01"))
                .thenReturn(true);

        notificationService.processNotificationEvent(event);

        verify(notificationRepository, never())
                .saveAndFlush(any(Notification.class));
    }

    @Test
    void preventConcurrentDuplicateKafkaEvent() {

        NotificationEvent event = mock(NotificationEvent.class);

        when(event.eventId()).thenReturn("test-event-02");

        when(validator.validate(event))
                .thenReturn(Set.of());

        when(notificationRepository.existsByEventId("test-event-02"))
                .thenReturn(false, true);

        when(notificationRepository.saveAndFlush(
                any(Notification.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate event"));

        assertDoesNotThrow(
                () -> notificationService
                        .processNotificationEvent(event));
    }

    @Test
    void rejectAnotherCustomersNotification() {

        when(notificationRepository
                .findByIdAndUserIdAndDeletedAtIsNull(5L, 2L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> notificationService.getNotification(2L, 5L));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void retrieveUnreadNotificationCount() {

        when(notificationRepository
                .countByUserIdAndReadAtIsNullAndDeletedAtIsNull(1L))
                .thenReturn(5L);

        assertEquals(
                new UnreadCountResponse(5L),
                notificationService.getUnreadCount(1L));
    }

    @Test
    void retrieveCustomerNotifications() {

        PageRequest pageable = PageRequest.of(0, 10);

        when(notificationRepository
                .findByUserIdAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                        1L, pageable))
                .thenReturn(Page.empty(pageable));

        assertNotNull(
                notificationService.getMyNotifications(
                        1L, false, 0, 10));
    }

    @Test
    void rejectInvalidPagination() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> notificationService.getMyNotifications(
                        1L, false, -1, 10));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(notificationRepository);
    }

    @Test
    void preventDeletingAnotherCustomersNotification() {

        when(notificationRepository.softDelete(
                eq(5L), eq(2L), any(Instant.class)))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> notificationService.deleteNotification(2L, 5L));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void deleteOwnedNotificationSuccessfully() {

        when(notificationRepository.softDelete(
                eq(5L), eq(1L), any(Instant.class)))
                .thenReturn(1);

        assertNotNull(
                notificationService.deleteNotification(1L, 5L));

        verify(notificationRepository).softDelete(
                eq(5L), eq(1L), any(Instant.class));
    }
}