package com.lifebridge.lifebridge_backend.repository;

import com.lifebridge.lifebridge_backend.entity.Medicine;
import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    
    List<Medicine> findByMedicalShopAndIsActiveTrue(MedicalShop medicalShop);
    
    List<Medicine> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
    
    List<Medicine> findByGenericNameContainingIgnoreCaseAndIsActiveTrue(String genericName);
    
    List<Medicine> findByCategoryAndIsActiveTrue(String category);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "(LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(m.genericName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(m.manufacturer) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Medicine> searchMedicines(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND m.stockQuantity > 0")
    List<Medicine> findAvailableMedicines();
    
    List<Medicine> findByMedicalShopIdAndIsActiveTrue(Long medicalShopId);
}