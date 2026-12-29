package com.shopverse.auth.repository;

import com.shopverse.auth.entity.PasswordResetToken;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT t FROM PasswordResetToken t
            WHERE t.userId = :userId
            """)
    Optional<PasswordResetToken> findByUserIdForUpdate(
            @Param("userId") Long userId);

    @Query("""
            SELECT t.userId FROM PasswordResetToken t
            WHERE t.tokenHash = :tokenHash
            """)
    Optional<Long> findUserIdByTokenHash(
            @Param("tokenHash") String tokenHash);
}