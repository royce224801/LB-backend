package com.lifebridge.lifebridge_backend.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lifebridge.lifebridge_backend.entity.Payment;
import com.lifebridge.lifebridge_backend.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<Payment> createPayment(
            @RequestParam Long orderId,
            @RequestParam String paymentMethod) {
        try {
            Payment.PaymentMethod method = Payment.PaymentMethod.valueOf(paymentMethod);
            Payment payment = paymentService.createPayment(orderId, method);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/initiate")
    public ResponseEntity<Map<String, String>> initiatePayment(@RequestParam String paymentId) {
        try {
            Optional<Payment> paymentOpt = paymentService.getPaymentByOrderId(Long.parseLong(paymentId));
            if (paymentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Payment payment = paymentOpt.get();
            String paymentUrl = paymentService.initiatePaymentGateway(payment);
            
            return ResponseEntity.ok(Map.of(
                "paymentUrl", paymentUrl,
                "paymentId", payment.getPaymentId(),
                "amount", payment.getAmount().toString(),
                "currency", payment.getCurrency()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> paymentWebhook(@RequestBody Map<String, String> payload) {
        try {
            String paymentId = payload.get("paymentId");
            String status = payload.get("status");
            String transactionId = payload.get("transactionId");
            String gatewayResponse = payload.get("gatewayResponse");

            paymentService.handlePaymentWebhook(paymentId, status, transactionId, gatewayResponse);
            return ResponseEntity.ok("Webhook processed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Webhook processing failed");
        }
    }

    @PostMapping("/refund")
    public ResponseEntity<Payment> refundPayment(@RequestParam String paymentId) {
        try {
            Payment payment = paymentService.refundPayment(paymentId);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(@PathVariable Long orderId) {
        Optional<Payment> payment = paymentService.getPaymentByOrderId(orderId);
        return payment.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
}