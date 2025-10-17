package com.lifebridge.lifebridge_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.User;

@Repository
public interface MedicalShopRepository extends JpaRepository<MedicalShop, Long> {
    
    Optional<MedicalShop> findByOwner(User owner);
    
    Optional<MedicalShop> findByEmail(String email);
    
    List<MedicalShop> findByIsActiveTrueOrderByRatingDesc();
    
    @Query("SELECT m FROM MedicalShop m WHERE m.isActive = true AND " +
           "(LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(m.address) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<MedicalShop> searchShops(@Param("searchTerm") String searchTerm);
    
    List<MedicalShop> findByAddressContainingIgnoreCaseAndIsActiveTrue(String address);
}