package com.lifebridge.lifebridge_backend.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lifebridge.lifebridge_backend.entity.MedicineOrder;
import com.lifebridge.lifebridge_backend.entity.Payment;
import com.lifebridge.lifebridge_backend.repository.MedicineOrderRepository;
import com.lifebridge.lifebridge_backend.repository.PaymentRepository;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private MedicineOrderRepository orderRepository;

    public Payment createPayment(Long orderId, Payment.PaymentMethod method) {
        Optional<MedicineOrder> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found");
        }

        MedicineOrder order = orderOpt.get();

        // Check if payment already exists for this order
        Optional<Payment> existingPayment = paymentRepository.findByOrder(order);
        if (existingPayment.isPresent()) {
            return existingPayment.get();
        }

        Payment payment = new Payment();
        payment.setPaymentId(generatePaymentId());
        payment.setOrder(order);
        payment.setAmount(order.getFinalAmount());
        payment.setMethod(method);
        payment.setStatus(Payment.PaymentStatus.PENDING);

        if (method == Payment.PaymentMethod.CASH_ON_DELIVERY) {
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            payment.setPaymentDateTime(LocalDateTime.now());
            // Update order payment status
            order.setPaymentStatus(MedicineOrder.PaymentStatus.PAID);
            orderRepository.save(order);
        }

        return paymentRepository.save(payment);
    }

    public Payment processPayment(String paymentId, String transactionId, String gatewayResponse) {
        Optional<Payment> paymentOpt = paymentRepository.findByPaymentId(paymentId);
        if (paymentOpt.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }

        Payment payment = paymentOpt.get();
        payment.setTransactionId(transactionId);
        payment.setGatewayResponse(gatewayResponse);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setPaymentDateTime(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        // Update order payment status
        MedicineOrder order = payment.getOrder();
        order.setPaymentStatus(MedicineOrder.PaymentStatus.PAID);
        order.setPaymentTransactionId(transactionId);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    public Payment failPayment(String paymentId, String failureReason) {
        Optional<Payment> paymentOpt = paymentRepository.findByPaymentId(paymentId);
        if (paymentOpt.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }

        Payment payment = paymentOpt.get();
        payment.setStatus(Payment.PaymentStatus.FAILED);
        payment.setFailureReason(failureReason);
        payment.setUpdatedAt(LocalDateTime.now());

        // Update order payment status
        MedicineOrder order = payment.getOrder();
        order.setPaymentStatus(MedicineOrder.PaymentStatus.FAILED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    public Payment refundPayment(String paymentId) {
        Optional<Payment> paymentOpt = paymentRepository.findByPaymentId(paymentId);
        if (paymentOpt.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }

        Payment payment = paymentOpt.get();
        if (payment.getStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new RuntimeException("Cannot refund payment that was not successful");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setUpdatedAt(LocalDateTime.now());

        // Update order payment status
        MedicineOrder order = payment.getOrder();
        order.setPaymentStatus(MedicineOrder.PaymentStatus.REFUNDED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    public Optional<Payment> getPaymentByOrderId(Long orderId) {
        Optional<MedicineOrder> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return Optional.empty();
        }

        return paymentRepository.findByOrder(orderOpt.get());
    }

    private String generatePaymentId() {
        return "PAY_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    // Mock payment gateway integration
    public String initiatePaymentGateway(Payment payment) {
        // This would integrate with actual payment gateways like Razorpay, Stripe, etc.
        // For now, returning a mock response
        
        if (payment.getMethod() == Payment.PaymentMethod.CASH_ON_DELIVERY) {
            return "COD_SUCCESS";
        }

        // Mock payment gateway URL
        return "https://payment-gateway.example.com/pay?paymentId=" + payment.getPaymentId() + 
               "&amount=" + payment.getAmount() + 
               "&currency=" + payment.getCurrency();
    }

    // Webhook endpoint for payment gateway callbacks
    public void handlePaymentWebhook(String paymentId, String status, String transactionId, String gatewayResponse) {
        if ("SUCCESS".equals(status)) {
            processPayment(paymentId, transactionId, gatewayResponse);
        } else {
            failPayment(paymentId, "Payment failed from gateway");
        }
    }
}