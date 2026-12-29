package com.shopverse.notification.repository;

import com.shopverse.notification.entity.Notification;
import com.shopverse.notification.entity.NotificationType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface NotificationRepository
                extends JpaRepository<Notification, Long> {

        boolean existsByEventId(String eventId);

        Optional<Notification> findByEventId(String eventId);

        Optional<Notification> findByIdAndUserIdAndDeletedAtIsNull(
                        Long id,
                        Long userId);

        Page<Notification> findByUserIdAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                        Long userId,
                        Pageable pageable);

        Page<Notification> findByUserIdAndReadAtIsNullAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                        Long userId,
                        Pageable pageable);

        Page<Notification> findAllByDeletedAtIsNullOrderByCreatedAtDescIdDesc(
                        Pageable pageable);

        long countByUserIdAndReadAtIsNullAndDeletedAtIsNull(
                        Long userId);

        @Query("""
                        SELECT n FROM Notification n
                        WHERE n.deletedAt IS NULL
                        AND (:userId IS NULL OR n.userId = :userId)
                        AND (:orderId IS NULL OR n.orderId = :orderId)
                        AND (:type IS NULL OR n.type = :type)
                        AND (
                            :readStatus IS NULL
                            OR (:readStatus = true AND n.readAt IS NOT NULL)
                            OR (:readStatus = false AND n.readAt IS NULL)
                        )
                        ORDER BY n.createdAt DESC, n.id DESC
                        """)
        Page<Notification> findAdminNotifications(

                        @Param("userId") Long userId,

                        @Param("orderId") Long orderId,

                        @Param("type") NotificationType type,

                        @Param("readStatus") Boolean readStatus,

                        Pageable pageable);

        @Transactional
        @Modifying(clearAutomatically = true)
        @Query("""
                        UPDATE Notification n
                        SET n.readAt = :readAt
                        WHERE n.id = :id
                        AND n.userId = :userId
                        AND n.readAt IS NULL
                        AND n.deletedAt IS NULL
                        """)
        int markAsRead(
                        @Param("id") Long id,
                        @Param("userId") Long userId,
                        @Param("readAt") Instant readAt);

        @Transactional
        @Modifying(clearAutomatically = true)
        @Query("""
                        UPDATE Notification n
                        SET n.readAt = :readAt
                        WHERE n.userId = :userId
                        AND n.readAt IS NULL
                        AND n.deletedAt IS NULL
                        """)
        int markAllAsRead(
                        @Param("userId") Long userId,
                        @Param("readAt") Instant readAt);

        @Transactional
        @Modifying(clearAutomatically = true)
        @Query("""
                        UPDATE Notification n
                        SET n.deletedAt = :deletedAt
                        WHERE n.id = :id
                        AND n.userId = :userId
                        AND n.deletedAt IS NULL
                        """)
        int softDelete(
                        @Param("id") Long id,
                        @Param("userId") Long userId,
                        @Param("deletedAt") Instant deletedAt);
}