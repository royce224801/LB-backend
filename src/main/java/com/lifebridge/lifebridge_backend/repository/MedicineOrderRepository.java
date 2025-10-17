package com.lifebridge.lifebridge_backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.MedicineOrder;
import com.lifebridge.lifebridge_backend.entity.User;

@Repository
public interface MedicineOrderRepository extends JpaRepository<MedicineOrder, Long> {
    
    List<MedicineOrder> findByCustomerOrderByOrderDateTimeDesc(User customer);
    
    List<MedicineOrder> findByMedicalShopOrderByOrderDateTimeDesc(MedicalShop medicalShop);
    
    Optional<MedicineOrder> findByOrderNumber(String orderNumber);
    
    List<MedicineOrder> findByStatusOrderByOrderDateTimeDesc(MedicineOrder.OrderStatus status);
    
    @Query("SELECT o FROM MedicineOrder o WHERE o.customer = :customer AND " +
           "o.orderDateTime BETWEEN :startDate AND :endDate ORDER BY o.orderDateTime DESC")
    List<MedicineOrder> findByCustomerAndDateRange(@Param("customer") User customer, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM MedicineOrder o WHERE o.medicalShop = :shop AND " +
           "o.status IN :statuses ORDER BY o.orderDateTime DESC")
    List<MedicineOrder> findByMedicalShopAndStatusIn(@Param("shop") MedicalShop shop, 
                                                     @Param("statuses") List<MedicineOrder.OrderStatus> statuses);
}