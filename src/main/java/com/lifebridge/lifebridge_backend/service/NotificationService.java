package com.lifebridge.lifebridge_backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.Medicine;
import com.lifebridge.lifebridge_backend.entity.MedicineOrder;
import com.lifebridge.lifebridge_backend.entity.NotificationSettings;
import com.lifebridge.lifebridge_backend.entity.Payment;
import com.lifebridge.lifebridge_backend.repository.MedicalShopRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineOrderRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineRepository;
import com.lifebridge.lifebridge_backend.repository.NotificationSettingsRepository;
import com.lifebridge.lifebridge_backend.repository.PaymentRepository;

@Service
public class NotificationService {

    @Autowired
    private NotificationSettingsRepository notificationSettingsRepository;

    @Autowired
    private MedicineOrderRepository medicineOrderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private MedicalShopRepository medicalShopRepository;

    public NotificationSettings getUserNotificationSettings(Long userId) {
        Optional<NotificationSettings> settings = notificationSettingsRepository.findByUserId(userId);
        if (settings.isPresent()) {
            return settings.get();
        } else {
            // Create default settings for new user
            NotificationSettings defaultSettings = new NotificationSettings(userId);
            return notificationSettingsRepository.save(defaultSettings);
        }
    }

    public NotificationSettings updateUserNotificationSettings(Long userId, NotificationSettings settings) {
        Optional<NotificationSettings> existingSettings = notificationSettingsRepository.findByUserId(userId);
        
        NotificationSettings settingsToUpdate;
        if (existingSettings.isPresent()) {
            settingsToUpdate = existingSettings.get();
        } else {
            settingsToUpdate = new NotificationSettings(userId);
        }

        // Update all settings
        settingsToUpdate.setOrderPlaced(settings.getOrderPlaced());
        settingsToUpdate.setOrderConfirmed(settings.getOrderConfirmed());
        settingsToUpdate.setOrderPacked(settings.getOrderPacked());
        settingsToUpdate.setOrderShipped(settings.getOrderShipped());
        settingsToUpdate.setOrderOutForDelivery(settings.getOrderOutForDelivery());
        settingsToUpdate.setOrderDelivered(settings.getOrderDelivered());
        settingsToUpdate.setOrderCancelled(settings.getOrderCancelled());
        settingsToUpdate.setPaymentSuccess(settings.getPaymentSuccess());
        settingsToUpdate.setPaymentFailed(settings.getPaymentFailed());
        settingsToUpdate.setMedicineReminders(settings.getMedicineReminders());
        settingsToUpdate.setInventoryAlerts(settings.getInventoryAlerts());
        settingsToUpdate.setPromotionalOffers(settings.getPromotionalOffers());
        settingsToUpdate.setEmailNotifications(settings.getEmailNotifications());
        settingsToUpdate.setSmsNotifications(settings.getSmsNotifications());
        settingsToUpdate.setPushNotifications(settings.getPushNotifications());

        return notificationSettingsRepository.save(settingsToUpdate);
    }

    public void sendTestNotification(Long userId) {
        NotificationSettings settings = getUserNotificationSettings(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("type", "test");
        data.put("timestamp", LocalDateTime.now().toString());

        if (settings.getPushNotifications()) {
            sendPushNotification(userId, "Test Notification", "This is a test notification from LifeBridge app!", data);
        }

        if (settings.getEmailNotifications()) {
            sendEmailNotification(userId, "Test Email", "This is a test email notification from LifeBridge app!");
        }

        if (settings.getSmsNotifications()) {
            sendSMSNotification(userId, "Test SMS from LifeBridge app!");
        }

        System.out.println("Test notifications sent to user: " + userId);
    }

    public void sendNotification(Long userId, String type, String message, Map<String, Object> data) {
        NotificationSettings settings = getUserNotificationSettings(userId);
        
        // Check if user wants to receive this type of notification
        boolean shouldSend = false;
        
        switch (type.toLowerCase()) {
            case "order_placed":
                shouldSend = settings.getOrderPlaced();
                break;
            case "order_confirmed":
                shouldSend = settings.getOrderConfirmed();
                break;
            case "order_packed":
                shouldSend = settings.getOrderPacked();
                break;
            case "order_shipped":
                shouldSend = settings.getOrderShipped();
                break;
            case "order_out_for_delivery":
                shouldSend = settings.getOrderOutForDelivery();
                break;
            case "order_delivered":
                shouldSend = settings.getOrderDelivered();
                break;
            case "order_cancelled":
                shouldSend = settings.getOrderCancelled();
                break;
            case "payment_success":
                shouldSend = settings.getPaymentSuccess();
                break;
            case "payment_failed":
                shouldSend = settings.getPaymentFailed();
                break;
            case "medicine_reminder":
                shouldSend = settings.getMedicineReminders();
                break;
            case "inventory_alert":
                shouldSend = settings.getInventoryAlerts();
                break;
            case "promotional_offer":
                shouldSend = settings.getPromotionalOffers();
                break;
            default:
                shouldSend = true; // Send by default for unknown types
        }

        if (!shouldSend) {
            System.out.println("User " + userId + " has disabled notifications for type: " + type);
            return;
        }

        // Send notifications based on user preferences
        if (settings.getPushNotifications()) {
            sendPushNotification(userId, getNotificationTitle(type), message, data);
        }

        if (settings.getEmailNotifications() && isImportantNotification(type)) {
            sendEmailNotification(userId, getNotificationTitle(type), message);
        }

        if (settings.getSmsNotifications() && isCriticalNotification(type)) {
            sendSMSNotification(userId, message);
        }
    }

    public void sendOrderStatusNotification(Long orderId, String status) {
        Optional<MedicineOrder> orderOpt = medicineOrderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            System.err.println("Order not found: " + orderId);
            return;
        }

        MedicineOrder order = orderOpt.get();
        String message = getOrderStatusMessage(order.getOrderNumber(), status);
        String type = "order_" + status.toLowerCase().replace(" ", "_");
        
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", orderId);
        data.put("orderNumber", order.getOrderNumber());
        data.put("status", status);
        data.put("totalAmount", order.getTotalAmount());

        sendNotification(order.getCustomer().getId(), type, message, data);
    }

    public void sendPaymentStatusNotification(Long paymentId, String status) {
        Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
        if (!paymentOpt.isPresent()) {
            System.err.println("Payment not found: " + paymentId);
            return;
        }

        Payment payment = paymentOpt.get();
        MedicineOrder order = payment.getOrder();
        if (order == null) {
            System.err.println("Order not found for payment: " + paymentId);
            return;
        }

        String message = getPaymentStatusMessage(order.getOrderNumber(), status, payment.getAmount().doubleValue());
        String type = "payment_" + status.toLowerCase();
        
        Map<String, Object> data = new HashMap<>();
        data.put("paymentId", paymentId);
        data.put("orderId", order.getId());
        data.put("orderNumber", order.getOrderNumber());
        data.put("amount", payment.getAmount());
        data.put("status", status);

        sendNotification(order.getCustomer().getId(), type, message, data);
    }

    public void sendMedicineReminder(Long userId, String medicineName, String reminderTime) {
        String message = String.format("It's time to take your medicine: %s. Scheduled for %s", 
                                     medicineName, reminderTime);
        
        Map<String, Object> data = new HashMap<>();
        data.put("medicineName", medicineName);
        data.put("reminderTime", reminderTime);
        data.put("type", "medicine_reminder");

        sendNotification(userId, "medicine_reminder", message, data);
    }

    public void sendInventoryAlert(Long shopId, Long medicineId, Integer currentStock) {
        Optional<MedicalShop> shopOpt = medicalShopRepository.findById(shopId);
        Optional<Medicine> medicineOpt = medicineRepository.findById(medicineId);
        
        if (!shopOpt.isPresent() || !medicineOpt.isPresent()) {
            System.err.println("Shop or Medicine not found for inventory alert");
            return;
        }

        MedicalShop shop = shopOpt.get();
        Medicine medicine = medicineOpt.get();
        
        String message = String.format("Low stock alert: %s has only %d units left in your shop", 
                                     medicine.getName(), currentStock);
        
        Map<String, Object> data = new HashMap<>();
        data.put("shopId", shopId);
        data.put("medicineId", medicineId);
        data.put("medicineName", medicine.getName());
        data.put("currentStock", currentStock);
        data.put("type", "inventory_alert");

        sendNotification(shop.getOwner().getId(), "inventory_alert", message, data);
    }

    public Object getNotificationHistory(Long userId, int page, int size) {
        // In a real implementation, this would return a paginated list of notifications
        Map<String, Object> response = new HashMap<>();
        response.put("notifications", new ArrayList<>());
        response.put("totalElements", 0);
        response.put("totalPages", 0);
        response.put("currentPage", page);
        response.put("size", size);
        
        return response;
    }

    public void markAsRead(Long notificationId) {
        // In a real implementation, this would mark a specific notification as read
        System.out.println("Marked notification as read: " + notificationId);
    }

    public void markAllAsRead(Long userId) {
        // In a real implementation, this would mark all notifications for a user as read
        System.out.println("Marked all notifications as read for user: " + userId);
    }

    // Private helper methods
    private void sendPushNotification(Long userId, String title, String message, Map<String, Object> data) {
        // Implementation for push notification using FCM or similar service
        System.out.println("Push notification sent to user " + userId + ": " + title + " - " + message);
    }

    private void sendEmailNotification(Long userId, String subject, String message) {
        // Implementation for email notification
        System.out.println("Email notification sent to user " + userId + ": " + subject + " - " + message);
    }

    private void sendSMSNotification(Long userId, String message) {
        // Implementation for SMS notification
        System.out.println("SMS notification sent to user " + userId + ": " + message);
    }

    private String getNotificationTitle(String type) {
        switch (type.toLowerCase()) {
            case "order_placed": return "Order Placed";
            case "order_confirmed": return "Order Confirmed";
            case "order_packed": return "Order Packed";
            case "order_shipped": return "Order Shipped";
            case "order_out_for_delivery": return "Out for Delivery";
            case "order_delivered": return "Order Delivered";
            case "order_cancelled": return "Order Cancelled";
            case "payment_success": return "Payment Successful";
            case "payment_failed": return "Payment Failed";
            case "medicine_reminder": return "Medicine Reminder";
            case "inventory_alert": return "Low Stock Alert";
            case "promotional_offer": return "Special Offer";
            default: return "LifeBridge Notification";
        }
    }

    private boolean isImportantNotification(String type) {
        return type.contains("order") || type.contains("payment");
    }

    private boolean isCriticalNotification(String type) {
        return type.equals("order_delivered") || type.equals("payment_failed") || 
               type.equals("order_cancelled") || type.equals("medicine_reminder");
    }

    private String getOrderStatusMessage(String orderNumber, String status) {
        switch (status.toLowerCase()) {
            case "placed":
                return String.format("Your order %s has been placed successfully!", orderNumber);
            case "confirmed":
                return String.format("Your order %s has been confirmed by the pharmacy.", orderNumber);
            case "packed":
                return String.format("Your order %s has been packed and ready for shipping.", orderNumber);
            case "shipped":
                return String.format("Your order %s has been shipped and is on the way.", orderNumber);
            case "out_for_delivery":
                return String.format("Your order %s is out for delivery!", orderNumber);
            case "delivered":
                return String.format("Your order %s has been delivered successfully!", orderNumber);
            case "cancelled":
                return String.format("Your order %s has been cancelled.", orderNumber);
            default:
                return String.format("Status update for order %s: %s", orderNumber, status);
        }
    }

    private String getPaymentStatusMessage(String orderNumber, String status, Double amount) {
        switch (status.toLowerCase()) {
            case "success":
                return String.format("Payment of ₹%.2f for order %s was successful!", amount, orderNumber);
            case "failed":
                return String.format("Payment of ₹%.2f for order %s failed. Please retry.", amount, orderNumber);
            case "pending":
                return String.format("Payment of ₹%.2f for order %s is being processed.", amount, orderNumber);
            case "refunded":
                return String.format("Payment of ₹%.2f for order %s has been refunded.", amount, orderNumber);
            default:
                return String.format("Payment update for order %s: %s", orderNumber, status);
        }
    }
}