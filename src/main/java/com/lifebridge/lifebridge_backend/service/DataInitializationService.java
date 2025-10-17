package com.lifebridge.lifebridge_backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.Medicine;
import com.lifebridge.lifebridge_backend.entity.MedicineOrder;
import com.lifebridge.lifebridge_backend.entity.OrderItem;
import com.lifebridge.lifebridge_backend.entity.User;
import com.lifebridge.lifebridge_backend.repository.MedicalShopRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineOrderRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineRepository;
import com.lifebridge.lifebridge_backend.repository.UserRepository;

@Service
@Transactional
public class DataInitializationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicalShopRepository medicalShopRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private MedicineOrderRepository medicineOrderRepository;

    public void initializeData() {
        // Check if data already exists
        if (userRepository.count() > 0) {
            System.out.println("Data already exists, skipping initialization...");
            return;
        }

        System.out.println("Initializing sample data...");

        // Create sample users
        createUser("admin@lifebridge.com", "Admin User", "9876543210", User.UserRole.ADMIN);
        User shopOwner = createUser("shop@lifebridge.com", "Shop Owner", "9876543211", User.UserRole.SHOP_OWNER);
        User john = createUser("john@example.com", "John Doe", "9876543212", User.UserRole.CUSTOMER);
        User jane = createUser("jane@example.com", "Jane Smith", "9876543213", User.UserRole.CUSTOMER);

        // Create sample medical shop
        MedicalShop shop = createMedicalShop(shopOwner);

        // Create sample medicines
        List<Medicine> medicines = createSampleMedicines(shop);

        // Create sample orders
        createSampleOrders(shop, john, jane, medicines);

        System.out.println("Sample data initialization completed!");
    }

    public void resetAndInitializeData() {
        System.out.println("Resetting database and initializing fresh data...");
        
        // Clear existing data
        medicineRepository.deleteAll();
        medicalShopRepository.deleteAll();
        userRepository.deleteAll();
        
        // Initialize fresh data
        initializeData();
        
        System.out.println("Database reset and fresh data initialization completed!");
    }

    private User createUser(String email, String name, String phone, User.UserRole role) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPhone(phone);
        user.setRole(role);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private MedicalShop createMedicalShop(User owner) {
        MedicalShop shop = new MedicalShop();
        shop.setName("LifeBridge Pharmacy");
        shop.setAddress("123 Main Street, Medical District, City, State 12345");
        shop.setPhone("080-12345678");
        shop.setEmail("shop@lifebridge.com");
        shop.setLicenseNumber("PH123456789");
        shop.setIsActive(true);
        shop.setOwner(owner);
        shop.setCreatedAt(LocalDateTime.now());
        shop.setUpdatedAt(LocalDateTime.now());
        return medicalShopRepository.save(shop);
    }

    private List<Medicine> createSampleMedicines(MedicalShop shop) {
        List<Medicine> medicines = List.of(
            createMedicine("Paracetamol 500mg", "Paracetamol", "ABC Pharma", 
                "Pain reliever and fever reducer", "Pain Relief", 
                new BigDecimal("50.00"), 100, "Tablets", 
                LocalDate.of(2025, 12, 31), "NO", shop),
                
            createMedicine("Vitamin D3 Capsules", "Cholecalciferol", "Health Plus", 
                "Vitamin D3 supplement for bone health", "Vitamins", 
                new BigDecimal("150.00"), 50, "Capsules", 
                LocalDate.of(2025, 8, 15), "NO", shop),
                
            createMedicine("Cough Syrup", "Dextromethorphan", "MediCare", 
                "Cough suppressant syrup", "Respiratory", 
                new BigDecimal("120.00"), 30, "Bottles", 
                LocalDate.of(2025, 6, 20), "NO", shop),
                
            createMedicine("Amoxicillin 250mg", "Amoxicillin", "Antibio Labs", 
                "Antibiotic for bacterial infections", "Antibiotics", 
                new BigDecimal("80.00"), 40, "Capsules", 
                LocalDate.of(2025, 10, 30), "YES", shop),
                
            createMedicine("Ibuprofen 400mg", "Ibuprofen", "Pain Away Inc", 
                "Anti-inflammatory and pain reliever", "Pain Relief", 
                new BigDecimal("60.00"), 75, "Tablets", 
                LocalDate.of(2025, 11, 15), "NO", shop),
                
            createMedicine("Cetirizine 10mg", "Cetirizine", "Allergy Free Ltd", 
                "Antihistamine for allergies", "Allergy", 
                new BigDecimal("45.00"), 80, "Tablets", 
                LocalDate.of(2025, 9, 10), "NO", shop),
                
            createMedicine("Omeprazole 20mg", "Omeprazole", "Gastro Med", 
                "Proton pump inhibitor for acid reflux", "Gastro", 
                new BigDecimal("90.00"), 35, "Capsules", 
                LocalDate.of(2025, 7, 25), "NO", shop),
                
            createMedicine("Multivitamin Tablets", "Mixed Vitamins", "Vita Health", 
                "Daily multivitamin supplement", "Vitamins", 
                new BigDecimal("200.00"), 60, "Tablets", 
                LocalDate.of(2025, 12, 5), "NO", shop),
                
            createMedicine("Insulin Pen", "Human Insulin", "Diabetes Care Co", 
                "Fast-acting insulin for diabetes", "Diabetes", 
                new BigDecimal("350.00"), 20, "Pens", 
                LocalDate.of(2025, 5, 30), "YES", shop),
                
            createMedicine("Blood Pressure Tablets", "Amlodipine", "Cardio Pharma", 
                "Calcium channel blocker for hypertension", "Cardiovascular", 
                new BigDecimal("160.00"), 45, "Tablets", 
                LocalDate.of(2025, 8, 20), "YES", shop)
        );

        List<Medicine> savedMedicines = medicineRepository.saveAll(medicines);
        System.out.println("Created " + savedMedicines.size() + " sample medicines");
        return savedMedicines;
    }

    private Medicine createMedicine(String name, String genericName, String manufacturer,
                                  String description, String category, BigDecimal price,
                                  Integer stockQuantity, String unit, LocalDate expiryDate,
                                  String prescriptionRequired, MedicalShop shop) {
        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setGenericName(genericName);
        medicine.setManufacturer(manufacturer);
        medicine.setDescription(description);
        medicine.setCategory(category);
        medicine.setPrice(price);
        medicine.setStockQuantity(stockQuantity);
        medicine.setUnit(unit);
        medicine.setExpiryDate(expiryDate);
        medicine.setPrescriptionRequired(prescriptionRequired);
        medicine.setImageUrl(""); // Empty for now
        medicine.setIsActive(true);
        medicine.setMedicalShop(shop);
        medicine.setCreatedAt(LocalDateTime.now());
        medicine.setUpdatedAt(LocalDateTime.now());
        return medicine;
    }

    private void createSampleOrders(MedicalShop shop, User customer1, User customer2, List<Medicine> medicines) {
        // Order 1 - Pending
        MedicineOrder order1 = createOrder(customer1, shop, MedicineOrder.OrderStatus.PENDING);
        createOrderItem(order1, medicines.get(0), 2); // Paracetamol
        createOrderItem(order1, medicines.get(2), 1); // Cough Syrup
        calculateOrderTotal(order1);
        medicineOrderRepository.save(order1);

        // Order 2 - Confirmed
        MedicineOrder order2 = createOrder(customer2, shop, MedicineOrder.OrderStatus.CONFIRMED);
        createOrderItem(order2, medicines.get(1), 1); // Vitamin D3
        createOrderItem(order2, medicines.get(4), 3); // Ibuprofen
        calculateOrderTotal(order2);
        medicineOrderRepository.save(order2);

        // Order 3 - Out for Delivery
        MedicineOrder order3 = createOrder(customer1, shop, MedicineOrder.OrderStatus.OUT_FOR_DELIVERY);
        createOrderItem(order3, medicines.get(3), 1); // Amoxicillin
        createOrderItem(order3, medicines.get(5), 2); // Cetirizine
        calculateOrderTotal(order3);
        medicineOrderRepository.save(order3);

        // Order 4 - Delivered
        MedicineOrder order4 = createOrder(customer2, shop, MedicineOrder.OrderStatus.DELIVERED);
        createOrderItem(order4, medicines.get(6), 1); // Omeprazole
        createOrderItem(order4, medicines.get(7), 2); // Multivitamin
        calculateOrderTotal(order4);
        medicineOrderRepository.save(order4);

        // Order 5 - Cancelled
        MedicineOrder order5 = createOrder(customer1, shop, MedicineOrder.OrderStatus.CANCELLED);
        createOrderItem(order5, medicines.get(8), 1); // Insulin Pen
        calculateOrderTotal(order5);
        medicineOrderRepository.save(order5);

        System.out.println("Created 5 sample orders with different statuses");
    }

    private MedicineOrder createOrder(User customer, MedicalShop shop, MedicineOrder.OrderStatus status) {
        MedicineOrder order = new MedicineOrder();
        order.setCustomer(customer);
        order.setMedicalShop(shop);
        order.setStatus(status);
        order.setOrderDateTime(LocalDateTime.now().minusDays((long) (Math.random() * 30)));
        order.setOrderItems(new java.util.ArrayList<>());
        order.setDeliveryCharges(BigDecimal.valueOf(50.0)); // Standard delivery charge
        order.setPaymentMethod(MedicineOrder.PaymentMethod.CASH_ON_DELIVERY);
        
        // Set delivery dates based on status
        switch (status) {
            case DELIVERED:
                order.setActualDeliveryTime(order.getOrderDateTime().plusDays(2));
                order.setPaymentStatus(MedicineOrder.PaymentStatus.PAID);
                break;
            case OUT_FOR_DELIVERY:
                order.setEstimatedDeliveryTime(LocalDateTime.now().plusDays(1));
                order.setPaymentStatus(MedicineOrder.PaymentStatus.PAID);
                break;
            case CONFIRMED:
            case PREPARING:
                order.setEstimatedDeliveryTime(LocalDateTime.now().plusDays(2));
                order.setPaymentStatus(MedicineOrder.PaymentStatus.PAID);
                break;
            case PENDING:
                order.setEstimatedDeliveryTime(LocalDateTime.now().plusDays(3));
                order.setPaymentStatus(MedicineOrder.PaymentStatus.PENDING);
                break;
            case CANCELLED:
            case RETURNED:
                // No delivery dates for cancelled/returned orders
                order.setCancelReason("Customer requested cancellation");
                order.setPaymentStatus(MedicineOrder.PaymentStatus.REFUNDED);
                break;
        }
        
        order.setCreatedAt(order.getOrderDateTime());
        order.setUpdatedAt(LocalDateTime.now());
        return order;
    }

    private void createOrderItem(MedicineOrder order, Medicine medicine, int quantity) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setMedicine(medicine);
        item.setQuantity(quantity);
        item.setUnitPrice(medicine.getPrice());
        item.setTotalPrice(medicine.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.getOrderItems().add(item);
    }

    private void calculateOrderTotal(MedicineOrder order) {
        BigDecimal itemsTotal = order.getOrderItems().stream()
            .map(OrderItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setTotalAmount(itemsTotal);
        order.setFinalAmount(itemsTotal.add(order.getDeliveryCharges()).subtract(order.getDiscountAmount()));
    }
}