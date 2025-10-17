package com.lifebridge.lifebridge_backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lifebridge.lifebridge_backend.dto.OrderRequestDTO;
import com.lifebridge.lifebridge_backend.dto.OrderResponseDTO;
import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.Medicine;
import com.lifebridge.lifebridge_backend.entity.MedicineOrder;
import com.lifebridge.lifebridge_backend.entity.OrderItem;
import com.lifebridge.lifebridge_backend.entity.OrderTracking;
import com.lifebridge.lifebridge_backend.entity.User;
import com.lifebridge.lifebridge_backend.repository.MedicalShopRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineOrderRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineRepository;
import com.lifebridge.lifebridge_backend.repository.OrderItemRepository;
import com.lifebridge.lifebridge_backend.repository.OrderTrackingRepository;
import com.lifebridge.lifebridge_backend.repository.UserRepository;

@Service
public class MedicineOrderService {

    @Autowired
    private MedicineOrderRepository orderRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private MedicalShopRepository medicalShopRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderTrackingRepository trackingRepository;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO orderRequest, String customerEmail) {
        // Find customer
        User customer = userRepository.findByEmail(customerEmail);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        // Find medical shop
        Optional<MedicalShop> shopOpt = medicalShopRepository.findById(orderRequest.getMedicalShopId());
        if (shopOpt.isEmpty()) {
            throw new RuntimeException("Medical shop not found");
        }

        MedicalShop shop = shopOpt.get();

        // Create order
        MedicineOrder order = new MedicineOrder();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setMedicalShop(shop);
        order.setDeliveryAddress(orderRequest.getDeliveryAddress());
        order.setCustomerPhone(orderRequest.getCustomerPhone());
        order.setSpecialInstructions(orderRequest.getSpecialInstructions());
        order.setPaymentMethod(MedicineOrder.PaymentMethod.valueOf(orderRequest.getPaymentMethod()));
        order.setOrderDateTime(LocalDateTime.now());
        order.setEstimatedDeliveryTime(LocalDateTime.now().plusHours(2)); // 2 hours estimate

        // Calculate total amount
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        // Save order first to get ID
        order = orderRepository.save(order);

        // Create order items
        for (OrderRequestDTO.OrderItemDTO itemDTO : orderRequest.getItems()) {
            Optional<Medicine> medicineOpt = medicineRepository.findById(itemDTO.getMedicineId());
            if (medicineOpt.isEmpty()) {
                throw new RuntimeException("Medicine not found: " + itemDTO.getMedicineId());
            }

            Medicine medicine = medicineOpt.get();
            
            // Check stock availability
            if (medicine.getStockQuantity() < itemDTO.getQuantity()) {
                throw new RuntimeException("Insufficient stock for medicine: " + medicine.getName());
            }

            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMedicine(medicine);
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setUnitPrice(medicine.getPrice());
            orderItem.setTotalPrice(medicine.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            orderItem.setPrescriptionImageUrl(itemDTO.getPrescriptionImageUrl());

            orderItemRepository.save(orderItem);

            // Update medicine stock
            medicine.setStockQuantity(medicine.getStockQuantity() - itemDTO.getQuantity());
            medicineRepository.save(medicine);

            totalAmount = totalAmount.add(orderItem.getTotalPrice());
        }

        // Calculate delivery charges and final amount
        BigDecimal deliveryCharges = calculateDeliveryCharges(totalAmount);
        BigDecimal finalAmount = totalAmount.add(deliveryCharges);

        // Update order totals
        order.setTotalAmount(totalAmount);
        order.setDeliveryCharges(deliveryCharges);
        order.setFinalAmount(finalAmount);
        order = orderRepository.save(order);

        // Create initial tracking entry
        createTrackingEntry(order, OrderTracking.TrackingStatus.ORDER_PLACED, 
                          "Order placed successfully", "Online");

        return convertToResponseDTO(order);
    }

    public List<OrderResponseDTO> getCustomerOrders(String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        return orderRepository.findByCustomerOrderByOrderDateTimeDesc(customer).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public List<OrderResponseDTO> getShopOrders(String shopOwnerEmail) {
        User shopOwner = userRepository.findByEmail(shopOwnerEmail);
        if (shopOwner == null || !shopOwner.getRole().equals(User.UserRole.SHOP_OWNER)) {
            throw new RuntimeException("Shop owner not found");
        }

        Optional<MedicalShop> shopOpt = medicalShopRepository.findByOwner(shopOwner);
        if (shopOpt.isEmpty()) {
            throw new RuntimeException("Medical shop not found");
        }

        return orderRepository.findByMedicalShopOrderByOrderDateTimeDesc(shopOpt.get()).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public OrderResponseDTO getOrderById(Long orderId) {
        Optional<MedicineOrder> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found");
        }

        return convertToResponseDTO(orderOpt.get());
    }

    public OrderResponseDTO updateOrderStatus(Long orderId, String status, String shopOwnerEmail) {
        Optional<MedicineOrder> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found");
        }

        MedicineOrder order = orderOpt.get();

        // Verify shop owner authorization
        User shopOwner = userRepository.findByEmail(shopOwnerEmail);
        if (shopOwner == null || !shopOwner.getRole().equals(User.UserRole.SHOP_OWNER)) {
            throw new RuntimeException("Unauthorized");
        }

        if (!order.getMedicalShop().getOwner().getId().equals(shopOwner.getId())) {
            throw new RuntimeException("Unauthorized: You can only update orders from your own shop");
        }

        // Update order status
        MedicineOrder.OrderStatus newStatus = MedicineOrder.OrderStatus.valueOf(status);
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        if (newStatus == MedicineOrder.OrderStatus.DELIVERED) {
            order.setActualDeliveryTime(LocalDateTime.now());
        }

        order = orderRepository.save(order);

        // Create tracking entry
        createTrackingEntry(order, OrderTracking.TrackingStatus.valueOf(status), 
                          "Status updated by shop owner", order.getMedicalShop().getName());

        return convertToResponseDTO(order);
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "LB" + timestamp;
    }

    private BigDecimal calculateDeliveryCharges(BigDecimal totalAmount) {
        // Free delivery for orders above 500
        if (totalAmount.compareTo(BigDecimal.valueOf(500)) >= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(50); // Flat 50 delivery charge
    }

    private void createTrackingEntry(MedicineOrder order, OrderTracking.TrackingStatus status, 
                                   String description, String location) {
        OrderTracking tracking = new OrderTracking();
        tracking.setOrder(order);
        tracking.setStatus(status);
        tracking.setDescription(description);
        tracking.setLocation(location);
        tracking.setTimestamp(LocalDateTime.now());
        trackingRepository.save(tracking);
    }

    private OrderResponseDTO convertToResponseDTO(MedicineOrder order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDeliveryCharges(order.getDeliveryCharges());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setFinalAmount(order.getFinalAmount());
        dto.setStatus(order.getStatus().toString());
        dto.setPaymentStatus(order.getPaymentStatus().toString());
        dto.setPaymentMethod(order.getPaymentMethod().toString());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setCustomerPhone(order.getCustomerPhone());
        dto.setSpecialInstructions(order.getSpecialInstructions());
        dto.setOrderDateTime(order.getOrderDateTime());
        dto.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        dto.setActualDeliveryTime(order.getActualDeliveryTime());
        
        if (order.getMedicalShop() != null) {
            dto.setShopName(order.getMedicalShop().getName());
            dto.setShopAddress(order.getMedicalShop().getAddress());
            dto.setShopPhone(order.getMedicalShop().getPhone());
        }

        // Get order items
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        dto.setItems(items.stream().map(item -> {
            OrderResponseDTO.OrderItemResponseDTO itemDTO = new OrderResponseDTO.OrderItemResponseDTO();
            itemDTO.setMedicineName(item.getMedicine().getName());
            itemDTO.setGenericName(item.getMedicine().getGenericName());
            itemDTO.setManufacturer(item.getMedicine().getManufacturer());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setUnitPrice(item.getUnitPrice());
            itemDTO.setTotalPrice(item.getTotalPrice());
            itemDTO.setUnit(item.getMedicine().getUnit());
            return itemDTO;
        }).collect(Collectors.toList()));

        // Get tracking history
        List<OrderTracking> trackingHistory = trackingRepository.findByOrderOrderByTimestampDesc(order);
        dto.setTrackingHistory(trackingHistory.stream().map(tracking -> {
            OrderResponseDTO.TrackingDTO trackingDTO = new OrderResponseDTO.TrackingDTO();
            trackingDTO.setStatus(tracking.getStatus().toString());
            trackingDTO.setDescription(tracking.getDescription());
            trackingDTO.setLocation(tracking.getLocation());
            trackingDTO.setTimestamp(tracking.getTimestamp());
            return trackingDTO;
        }).collect(Collectors.toList()));

        return dto;
    }
}