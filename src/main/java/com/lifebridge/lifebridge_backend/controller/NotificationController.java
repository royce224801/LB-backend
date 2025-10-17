package com.lifebridge.lifebridge_backend.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lifebridge.lifebridge_backend.entity.NotificationSettings;
import com.lifebridge.lifebridge_backend.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/settings")
    public ResponseEntity<NotificationSettings> getNotificationSettings() {
        // Get user ID from JWT token in real implementation
        Long userId = 1L; // Placeholder
        
        NotificationSettings settings = notificationService.getUserNotificationSettings(userId);
        return ResponseEntity.ok(settings);
    }

    @PutMapping("/settings")
    public ResponseEntity<NotificationSettings> updateNotificationSettings(
            @RequestBody NotificationSettings settings) {
        // Get user ID from JWT token in real implementation
        Long userId = 1L; // Placeholder
        
        NotificationSettings updatedSettings = notificationService.updateUserNotificationSettings(userId, settings);
        return ResponseEntity.ok(updatedSettings);
    }

    @PostMapping("/test")
    public ResponseEntity<Map<String, String>> sendTestNotification() {
        // Get user ID from JWT token in real implementation
        Long userId = 1L; // Placeholder
        
        notificationService.sendTestNotification(userId);
        return ResponseEntity.ok(Map.of("message", "Test notification sent successfully"));
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendNotification(
            @RequestBody Map<String, Object> notificationData) {
        
        String type = (String) notificationData.get("type");
        Long userId = Long.valueOf(notificationData.get("userId").toString());
        String message = (String) notificationData.get("message");
        Map<String, Object> data = (Map<String, Object>) notificationData.get("data");
        
        notificationService.sendNotification(userId, type, message, data);
        return ResponseEntity.ok(Map.of("message", "Notification sent successfully"));
    }

    @PostMapping("/order-status")
    public ResponseEntity<Map<String, String>> sendOrderStatusNotification(
            @RequestParam Long orderId,
            @RequestParam String status) {
        
        notificationService.sendOrderStatusNotification(orderId, status);
        return ResponseEntity.ok(Map.of("message", "Order status notification sent"));
    }

    @PostMapping("/payment-status")
    public ResponseEntity<Map<String, String>> sendPaymentStatusNotification(
            @RequestParam Long paymentId,
            @RequestParam String status) {
        
        notificationService.sendPaymentStatusNotification(paymentId, status);
        return ResponseEntity.ok(Map.of("message", "Payment status notification sent"));
    }

    @PostMapping("/medicine-reminder")
    public ResponseEntity<Map<String, String>> sendMedicineReminder(
            @RequestParam Long userId,
            @RequestParam String medicineName,
            @RequestParam String reminderTime) {
        
        notificationService.sendMedicineReminder(userId, medicineName, reminderTime);
        return ResponseEntity.ok(Map.of("message", "Medicine reminder sent"));
    }

    @PostMapping("/inventory-alert")
    public ResponseEntity<Map<String, String>> sendInventoryAlert(
            @RequestParam Long shopId,
            @RequestParam Long medicineId,
            @RequestParam Integer currentStock) {
        
        notificationService.sendInventoryAlert(shopId, medicineId, currentStock);
        return ResponseEntity.ok(Map.of("message", "Inventory alert sent"));
    }

    @GetMapping("/history")
    public ResponseEntity<Object> getNotificationHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Get user ID from JWT token in real implementation
        Long userId = 1L; // Placeholder
        
        Object history = notificationService.getNotificationHistory(userId, page, size);
        return ResponseEntity.ok(history);
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, String>> markAsRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(Map.of("message", "Notification marked as read"));
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<Map<String, String>> markAllAsRead() {
        // Get user ID from JWT token in real implementation
        Long userId = 1L; // Placeholder
        
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }
}