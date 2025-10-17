package com.lifebridge.lifebridge_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lifebridge.lifebridge_backend.dto.OrderRequestDTO;
import com.lifebridge.lifebridge_backend.dto.OrderResponseDTO;
import com.lifebridge.lifebridge_backend.service.MedicineOrderService;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class MedicineOrderController {

    @Autowired
    private MedicineOrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(
            @RequestBody OrderRequestDTO orderRequest,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            OrderResponseDTO order = orderService.createOrder(orderRequest, userEmail);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/customer")
    public ResponseEntity<List<OrderResponseDTO>> getCustomerOrders(
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            List<OrderResponseDTO> orders = orderService.getCustomerOrders(userEmail);
            return ResponseEntity.ok(orders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/shop")
    public ResponseEntity<List<OrderResponseDTO>> getShopOrders(
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            List<OrderResponseDTO> orders = orderService.getShopOrders(userEmail);
            return ResponseEntity.ok(orders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long orderId) {
        try {
            OrderResponseDTO order = orderService.getOrderById(orderId);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            OrderResponseDTO order = orderService.updateOrderStatus(orderId, status, userEmail);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}