package com.lifebridge.lifebridge_backend.dto;

import java.util.List;

public class OrderRequestDTO {
    private Long medicalShopId;
    private String deliveryAddress;
    private String customerPhone;
    private String specialInstructions;
    private String paymentMethod; // CASH_ON_DELIVERY, CREDIT_CARD, etc.
    private List<OrderItemDTO> items;

    // Constructor
    public OrderRequestDTO() {
    }

    // Getters and Setters
    public Long getMedicalShopId() {
        return medicalShopId;
    }

    public void setMedicalShopId(Long medicalShopId) {
        this.medicalShopId = medicalShopId;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    // Inner class for order items
    public static class OrderItemDTO {
        private Long medicineId;
        private Integer quantity;
        private String prescriptionImageUrl;

        public OrderItemDTO() {
        }

        public Long getMedicineId() {
            return medicineId;
        }

        public void setMedicineId(Long medicineId) {
            this.medicineId = medicineId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getPrescriptionImageUrl() {
            return prescriptionImageUrl;
        }

        public void setPrescriptionImageUrl(String prescriptionImageUrl) {
            this.prescriptionImageUrl = prescriptionImageUrl;
        }
    }
}