package com.lifebridge.lifebridge_backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_tracking")
public class OrderTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TrackingStatus status;
    
    private String description;
    private String location;
    private LocalDateTime timestamp = LocalDateTime.now();
    private String updatedBy; // User who updated the status

    @ManyToOne
    @JoinColumn(name = "order_id")
    private MedicineOrder order;

    // Constructor
    public OrderTracking() {
    }

    public enum TrackingStatus {
        ORDER_PLACED, ORDER_CONFIRMED, PREPARING, READY_FOR_PICKUP, 
        OUT_FOR_DELIVERY, DELIVERED, CANCELLED, RETURNED
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrackingStatus getStatus() {
        return status;
    }

    public void setStatus(TrackingStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public MedicineOrder getOrder() {
        return order;
    }

    public void setOrder(MedicineOrder order) {
        this.order = order;
    }
}