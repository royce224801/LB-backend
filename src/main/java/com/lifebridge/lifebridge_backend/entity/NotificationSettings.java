package com.lifebridge.lifebridge_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notification_settings")
public class NotificationSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "order_placed")
    private Boolean orderPlaced = true;
    
    @Column(name = "order_confirmed")
    private Boolean orderConfirmed = true;
    
    @Column(name = "order_packed")
    private Boolean orderPacked = true;
    
    @Column(name = "order_shipped")
    private Boolean orderShipped = true;
    
    @Column(name = "order_out_for_delivery")
    private Boolean orderOutForDelivery = true;
    
    @Column(name = "order_delivered")
    private Boolean orderDelivered = true;
    
    @Column(name = "order_cancelled")
    private Boolean orderCancelled = true;
    
    @Column(name = "payment_success")
    private Boolean paymentSuccess = true;
    
    @Column(name = "payment_failed")
    private Boolean paymentFailed = true;
    
    @Column(name = "medicine_reminders")
    private Boolean medicineReminders = true;
    
    @Column(name = "inventory_alerts")
    private Boolean inventoryAlerts = false;
    
    @Column(name = "promotional_offers")
    private Boolean promotionalOffers = false;
    
    @Column(name = "email_notifications")
    private Boolean emailNotifications = true;
    
    @Column(name = "sms_notifications")
    private Boolean smsNotifications = true;
    
    @Column(name = "push_notifications")
    private Boolean pushNotifications = true;

    // Constructors
    public NotificationSettings() {}

    public NotificationSettings(Long userId) {
        this.userId = userId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Boolean getOrderPlaced() {
        return orderPlaced;
    }

    public void setOrderPlaced(Boolean orderPlaced) {
        this.orderPlaced = orderPlaced;
    }

    public Boolean getOrderConfirmed() {
        return orderConfirmed;
    }

    public void setOrderConfirmed(Boolean orderConfirmed) {
        this.orderConfirmed = orderConfirmed;
    }

    public Boolean getOrderPacked() {
        return orderPacked;
    }

    public void setOrderPacked(Boolean orderPacked) {
        this.orderPacked = orderPacked;
    }

    public Boolean getOrderShipped() {
        return orderShipped;
    }

    public void setOrderShipped(Boolean orderShipped) {
        this.orderShipped = orderShipped;
    }

    public Boolean getOrderOutForDelivery() {
        return orderOutForDelivery;
    }

    public void setOrderOutForDelivery(Boolean orderOutForDelivery) {
        this.orderOutForDelivery = orderOutForDelivery;
    }

    public Boolean getOrderDelivered() {
        return orderDelivered;
    }

    public void setOrderDelivered(Boolean orderDelivered) {
        this.orderDelivered = orderDelivered;
    }

    public Boolean getOrderCancelled() {
        return orderCancelled;
    }

    public void setOrderCancelled(Boolean orderCancelled) {
        this.orderCancelled = orderCancelled;
    }

    public Boolean getPaymentSuccess() {
        return paymentSuccess;
    }

    public void setPaymentSuccess(Boolean paymentSuccess) {
        this.paymentSuccess = paymentSuccess;
    }

    public Boolean getPaymentFailed() {
        return paymentFailed;
    }

    public void setPaymentFailed(Boolean paymentFailed) {
        this.paymentFailed = paymentFailed;
    }

    public Boolean getMedicineReminders() {
        return medicineReminders;
    }

    public void setMedicineReminders(Boolean medicineReminders) {
        this.medicineReminders = medicineReminders;
    }

    public Boolean getInventoryAlerts() {
        return inventoryAlerts;
    }

    public void setInventoryAlerts(Boolean inventoryAlerts) {
        this.inventoryAlerts = inventoryAlerts;
    }

    public Boolean getPromotionalOffers() {
        return promotionalOffers;
    }

    public void setPromotionalOffers(Boolean promotionalOffers) {
        this.promotionalOffers = promotionalOffers;
    }

    public Boolean getEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(Boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public Boolean getSmsNotifications() {
        return smsNotifications;
    }

    public void setSmsNotifications(Boolean smsNotifications) {
        this.smsNotifications = smsNotifications;
    }

    public Boolean getPushNotifications() {
        return pushNotifications;
    }

    public void setPushNotifications(Boolean pushNotifications) {
        this.pushNotifications = pushNotifications;
    }
}