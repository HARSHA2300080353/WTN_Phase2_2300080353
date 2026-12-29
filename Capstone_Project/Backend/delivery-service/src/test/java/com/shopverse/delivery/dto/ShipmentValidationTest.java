package com.shopverse.delivery.dto;

import com.shopverse.delivery.entity.ShipmentStatus;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ShipmentValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setup() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cleanup() {
        factory.close();
    }

    @Test
    void acceptValidShipmentRequest() {

        CreateShipmentRequest request = new CreateShipmentRequest(
                8L,
                "ShopVerse Express",
                LocalDate.now().plusDays(3),
                "Vijayawada Warehouse");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectMissingOrderId() {

        CreateShipmentRequest request = new CreateShipmentRequest(
                null,
                "ShopVerse Express",
                LocalDate.now().plusDays(3),
                "Vijayawada");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("orderId")));
    }

    @Test
    void rejectNegativeOrderId() {

        CreateShipmentRequest request = new CreateShipmentRequest(
                -1L,
                "ShopVerse Express",
                LocalDate.now().plusDays(3),
                "Vijayawada");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("orderId")));
    }

    @Test
    void rejectMissingCourierName() {

        CreateShipmentRequest request = new CreateShipmentRequest(
                8L,
                "",
                LocalDate.now().plusDays(3),
                "Vijayawada");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("courierName")));
    }

    @Test
    void rejectPastDeliveryDate() {

        CreateShipmentRequest request = new CreateShipmentRequest(
                8L,
                "ShopVerse Express",
                LocalDate.now().minusDays(1),
                "Vijayawada");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("estimatedDeliveryDate")));
    }

    @Test
    void acceptValidShipmentStatusUpdate() {

        UpdateShipmentStatusRequest request = new UpdateShipmentStatusRequest(
                ShipmentStatus.SHIPPED,
                "Vijayawada",
                "Package dispatched");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectMissingShipmentStatus() {

        UpdateShipmentStatusRequest request = new UpdateShipmentStatusRequest(
                null,
                "Vijayawada",
                "Status update");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("status")));
    }

    @Test
    void rejectEmptyDeliveryLocation() {

        UpdateShipmentStatusRequest request = new UpdateShipmentStatusRequest(
                ShipmentStatus.DELIVERED,
                "",
                "Package delivered");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("location")));
    }

    @Test
    void rejectExcessiveDescriptionLength() {

        UpdateShipmentStatusRequest request = new UpdateShipmentStatusRequest(
                ShipmentStatus.PROCESSING,
                "Vijayawada",
                "A".repeat(501));

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath()
                        .toString().equals("description")));
    }
}