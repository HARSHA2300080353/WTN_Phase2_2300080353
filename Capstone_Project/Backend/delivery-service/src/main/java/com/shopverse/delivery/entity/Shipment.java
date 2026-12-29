package com.shopverse.delivery.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false, length = 60)
    private String orderNumber;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, unique = true, length = 50)
    private String trackingNumber;

    @Column(nullable = false, length = 100)
    private String courierName;

    @Column(nullable = false)
    private LocalDate estimatedDeliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShipmentStatus status = ShipmentStatus.CONFIRMED;

    @Column(length = 150)
    private String currentLocation;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ShipmentStatus pendingStatus;

    @Column(length = 150)
    private String pendingLocation;

    @Column(length = 500)
    private String pendingDescription;

    private Long pendingChangedBy;

    private LocalDateTime shippedAt;

    private LocalDateTime deliveredAt;

    @Column(name = "automation_started_at")
    private LocalDateTime automationStartedAt;

    @Column(name = "automation_duration_seconds")
    private Long automationDurationSeconds;
    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Shipment() {
    }

    @PrePersist
    public void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {

        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getCourierName() {
        return courierName;
    }

    public void setCourierName(String courierName) {
        this.courierName = courierName;
    }

    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    public void setEstimatedDeliveryDate(
            LocalDate estimatedDeliveryDate) {

        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(
            String currentLocation) {

        this.currentLocation = currentLocation;
    }

    public ShipmentStatus getPendingStatus() {
        return pendingStatus;
    }

    public void setPendingStatus(
            ShipmentStatus pendingStatus) {

        this.pendingStatus = pendingStatus;
    }

    public String getPendingLocation() {
        return pendingLocation;
    }

    public void setPendingLocation(
            String pendingLocation) {

        this.pendingLocation = pendingLocation;
    }

    public String getPendingDescription() {
        return pendingDescription;
    }

    public void setPendingDescription(
            String pendingDescription) {

        this.pendingDescription = pendingDescription;
    }

    public Long getPendingChangedBy() {
        return pendingChangedBy;
    }

    public void setPendingChangedBy(
            Long pendingChangedBy) {

        this.pendingChangedBy = pendingChangedBy;
    }

    public LocalDateTime getShippedAt() {
        return shippedAt;
    }

    public void setShippedAt(
            LocalDateTime shippedAt) {

        this.shippedAt = shippedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(
            LocalDateTime deliveredAt) {

        this.deliveredAt = deliveredAt;
    }

    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getAutomationStartedAt() {

        return automationStartedAt;
    }

    public void setAutomationStartedAt(
            LocalDateTime automationStartedAt) {

        this.automationStartedAt = automationStartedAt;
    }

    public Long getAutomationDurationSeconds() {

        return automationDurationSeconds;
    }

    public void setAutomationDurationSeconds(
            Long automationDurationSeconds) {

        this.automationDurationSeconds = automationDurationSeconds;
    }

}