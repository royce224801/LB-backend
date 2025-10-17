package com.lifebridge.lifebridge_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lifebridge.lifebridge_backend.dto.MedicalShopDTO;
import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.User;
import com.lifebridge.lifebridge_backend.repository.MedicalShopRepository;
import com.lifebridge.lifebridge_backend.repository.UserRepository;

@Service
public class MedicalShopService {

    @Autowired
    private MedicalShopRepository shopRepository;

    @Autowired
    private UserRepository userRepository;

    public List<MedicalShopDTO> getAllActiveShops() {
        return shopRepository.findByIsActiveTrueOrderByRatingDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicalShopDTO> searchShops(String searchTerm) {
        return shopRepository.searchShops(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<MedicalShopDTO> getShopById(Long id) {
        return shopRepository.findById(id)
                .map(this::convertToDTO);
    }

    public MedicalShopDTO registerShop(MedicalShopDTO shopDTO, String ownerEmail) {
        // Find the user who will be the shop owner
        User owner = userRepository.findByEmail(ownerEmail);
        if (owner == null) {
            throw new RuntimeException("User not found");
        }

        // Check if user already has a shop
        Optional<MedicalShop> existingShop = shopRepository.findByOwner(owner);
        if (existingShop.isPresent()) {
            throw new RuntimeException("User already has a registered medical shop");
        }

        // Update user role to SHOP_OWNER
        owner.setRole(User.UserRole.SHOP_OWNER);
        userRepository.save(owner);

        // Create new shop
        MedicalShop shop = convertToEntity(shopDTO);
        shop.setOwner(owner);
        shop.setCreatedAt(LocalDateTime.now());
        shop.setUpdatedAt(LocalDateTime.now());

        MedicalShop savedShop = shopRepository.save(shop);
        return convertToDTO(savedShop);
    }

    public MedicalShopDTO updateShop(Long id, MedicalShopDTO shopDTO, String ownerEmail) {
        Optional<MedicalShop> shopOpt = shopRepository.findById(id);
        if (shopOpt.isEmpty()) {
            throw new RuntimeException("Medical shop not found");
        }

        MedicalShop shop = shopOpt.get();

        // Verify ownership
        User owner = userRepository.findByEmail(ownerEmail);
        if (owner == null || !shop.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized: You can only update your own shop");
        }

        // Update shop details
        shop.setName(shopDTO.getName());
        shop.setAddress(shopDTO.getAddress());
        shop.setPhone(shopDTO.getPhone());
        shop.setEmail(shopDTO.getEmail());
        shop.setLicenseNumber(shopDTO.getLicenseNumber());
        shop.setOperatingHours(shopDTO.getOperatingHours());
        shop.setUpdatedAt(LocalDateTime.now());

        MedicalShop savedShop = shopRepository.save(shop);
        return convertToDTO(savedShop);
    }

    public void deleteShop(Long id, String ownerEmail) {
        Optional<MedicalShop> shopOpt = shopRepository.findById(id);
        if (shopOpt.isEmpty()) {
            throw new RuntimeException("Medical shop not found");
        }

        MedicalShop shop = shopOpt.get();

        // Verify ownership
        User owner = userRepository.findByEmail(ownerEmail);
        if (owner == null || !shop.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized: You can only delete your own shop");
        }

        shop.setIsActive(false);
        shop.setUpdatedAt(LocalDateTime.now());
        shopRepository.save(shop);
    }

    private MedicalShopDTO convertToDTO(MedicalShop shop) {
        MedicalShopDTO dto = new MedicalShopDTO();
        dto.setId(shop.getId());
        dto.setName(shop.getName());
        dto.setAddress(shop.getAddress());
        dto.setPhone(shop.getPhone());
        dto.setEmail(shop.getEmail());
        dto.setLicenseNumber(shop.getLicenseNumber());
        dto.setIsActive(shop.getIsActive());
        dto.setOperatingHours(shop.getOperatingHours());
        dto.setRating(shop.getRating());
        dto.setTotalRatings(shop.getTotalRatings());
        return dto;
    }

    private MedicalShop convertToEntity(MedicalShopDTO dto) {
        MedicalShop shop = new MedicalShop();
        shop.setName(dto.getName());
        shop.setAddress(dto.getAddress());
        shop.setPhone(dto.getPhone());
        shop.setEmail(dto.getEmail());
        shop.setLicenseNumber(dto.getLicenseNumber());
        shop.setOperatingHours(dto.getOperatingHours());
        shop.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        return shop;
    }
}