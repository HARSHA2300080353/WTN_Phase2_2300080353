package com.shopverse.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class AdminPasswordResetTest {

    @Test
    void generatePasswordHash() {

        String password = System.getenv("SHOPVERSE_RESET_PASSWORD");

        if (password == null || password.length() < 12) {

            throw new IllegalArgumentException(
                    "Set a new password of at least 12 characters");
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String encodedPassword = encoder.encode(password);

        System.out.println("RESET_HASH=" + encodedPassword);
    }
}