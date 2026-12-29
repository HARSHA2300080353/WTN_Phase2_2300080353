package com.shopverse.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AdminPasswordVerificationTest {

    @Test
    void verifyAdminPassword() throws Exception {

        String dbPassword = System.getenv("DB_PASSWORD");

        String adminPassword = System.getenv("SHOPVERSE_RESET_PASSWORD");

        assertNotNull(dbPassword, "Database password is missing");

        assertNotNull(adminPassword, "Admin password is missing");

        String url = "jdbc:mysql://127.0.0.1:3306/shopverse_auth";

        try (Connection connection = DriverManager.getConnection(
                url, "root", dbPassword);

                PreparedStatement statement = connection.prepareStatement(
                        "SELECT password FROM users "
                                + "WHERE id = 2 AND email = ? "
                                + "AND role = 'ADMIN'")) {

            statement.setString(1, "admin@example.com");

            try (ResultSet result = statement.executeQuery()) {

                assertTrue(result.next(), "Admin account not found");

                String storedHash = result.getString("password");

                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

                boolean matches = encoder.matches(adminPassword, storedHash);

                System.out.println("PASSWORD_MATCH=" + matches);

                assertTrue(matches,
                        "Entered password does not match stored hash");
            }
        }
    }
}