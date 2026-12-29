package com.shopverse.auth.repository;

import com.shopverse.auth.entity.User;
import com.shopverse.auth.entity.Role;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

        Optional<User> findByEmail(String email);

        boolean existsByEmail(String email);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT u FROM User u WHERE u.email = :email")
        Optional<User> findByEmailForUpdate(
                        @Param("email") String email);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT u FROM User u WHERE u.id = :id")
        Optional<User> findByIdForUpdate(
                        @Param("id") Long id);

        long countByRole(Role role);

        Optional<User> findByIdAndRole(Long id, Role role);

        @Query("""
                        SELECT u FROM User u
                        WHERE u.role = :role
                        AND (
                            :keyword = ''
                            OR LOCATE(LOWER(:keyword), LOWER(u.name)) > 0
                            OR LOCATE(LOWER(:keyword), LOWER(u.email)) > 0
                        )
                        """)
        Page<User> searchCustomers(
                        @Param("role") Role role,
                        @Param("keyword") String keyword,
                        Pageable pageable);
}