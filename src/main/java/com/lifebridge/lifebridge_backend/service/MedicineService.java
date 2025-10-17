package com.lifebridge.lifebridge_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lifebridge.lifebridge_backend.dto.MedicineDTO;
import com.lifebridge.lifebridge_backend.entity.MedicalShop;
import com.lifebridge.lifebridge_backend.entity.Medicine;
import com.lifebridge.lifebridge_backend.entity.User;
import com.lifebridge.lifebridge_backend.repository.MedicalShopRepository;
import com.lifebridge.lifebridge_backend.repository.MedicineRepository;
import com.lifebridge.lifebridge_backend.repository.UserRepository;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private MedicalShopRepository medicalShopRepository;

    @Autowired
    private UserRepository userRepository;

    public List<MedicineDTO> getAllMedicines() {
        return medicineRepository.findAvailableMedicines().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicineDTO> searchMedicines(String searchTerm) {
        return medicineRepository.searchMedicines(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicineDTO> getMedicinesByCategory(String category) {
        return medicineRepository.findByCategoryAndIsActiveTrue(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicineDTO> getMedicinesByShop(Long shopId) {
        return medicineRepository.findByMedicalShopIdAndIsActiveTrue(shopId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<MedicineDTO> getMedicineById(Long id) {
        return medicineRepository.findById(id)
                .map(this::convertToDTO);
    }

    public MedicineDTO addMedicine(MedicineDTO medicineDTO, String ownerEmail) {
        // Verify the user is a shop owner
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null || !user.getRole().equals(User.UserRole.SHOP_OWNER)) {
            throw new RuntimeException("Unauthorized: Only shop owners can add medicines");
        }

        Optional<MedicalShop> shopOpt = medicalShopRepository.findByOwner(user);
        if (shopOpt.isEmpty()) {
            throw new RuntimeException("Medical shop not found for this owner");
        }

        Medicine medicine = convertToEntity(medicineDTO);
        medicine.setMedicalShop(shopOpt.get());
        medicine.setCreatedAt(LocalDateTime.now());
        medicine.setUpdatedAt(LocalDateTime.now());

        Medicine savedMedicine = medicineRepository.save(medicine);
        return convertToDTO(savedMedicine);
    }

    public MedicineDTO updateMedicine(Long id, MedicineDTO medicineDTO, String ownerEmail) {
        Optional<Medicine> medicineOpt = medicineRepository.findById(id);
        if (medicineOpt.isEmpty()) {
            throw new RuntimeException("Medicine not found");
        }

        Medicine medicine = medicineOpt.get();
        
        // Verify the user owns this medicine's shop
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null || !user.getRole().equals(User.UserRole.SHOP_OWNER)) {
            throw new RuntimeException("Unauthorized: Only shop owners can update medicines");
        }

        if (!medicine.getMedicalShop().getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: You can only update medicines from your own shop");
        }

        // Update medicine details
        medicine.setName(medicineDTO.getName());
        medicine.setGenericName(medicineDTO.getGenericName());
        medicine.setManufacturer(medicineDTO.getManufacturer());
        medicine.setDescription(medicineDTO.getDescription());
        medicine.setCategory(medicineDTO.getCategory());
        medicine.setPrice(medicineDTO.getPrice());
        medicine.setStockQuantity(medicineDTO.getStockQuantity());
        medicine.setUnit(medicineDTO.getUnit());
        medicine.setExpiryDate(medicineDTO.getExpiryDate());
        medicine.setPrescriptionRequired(medicineDTO.getPrescriptionRequired());
        medicine.setImageUrl(medicineDTO.getImageUrl());
        medicine.setIsActive(medicineDTO.getIsActive());
        medicine.setUpdatedAt(LocalDateTime.now());

        Medicine savedMedicine = medicineRepository.save(medicine);
        return convertToDTO(savedMedicine);
    }

    public void deleteMedicine(Long id, String ownerEmail) {
        Optional<Medicine> medicineOpt = medicineRepository.findById(id);
        if (medicineOpt.isEmpty()) {
            throw new RuntimeException("Medicine not found");
        }

        Medicine medicine = medicineOpt.get();
        
        // Verify the user owns this medicine's shop
        User user = userRepository.findByEmail(ownerEmail);
        if (user == null || !user.getRole().equals(User.UserRole.SHOP_OWNER)) {
            throw new RuntimeException("Unauthorized: Only shop owners can delete medicines");
        }

        if (!medicine.getMedicalShop().getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: You can only delete medicines from your own shop");
        }

        medicine.setIsActive(false);
        medicine.setUpdatedAt(LocalDateTime.now());
        medicineRepository.save(medicine);
    }

    private MedicineDTO convertToDTO(Medicine medicine) {
        MedicineDTO dto = new MedicineDTO();
        dto.setId(medicine.getId());
        dto.setName(medicine.getName());
        dto.setGenericName(medicine.getGenericName());
        dto.setManufacturer(medicine.getManufacturer());
        dto.setDescription(medicine.getDescription());
        dto.setCategory(medicine.getCategory());
        dto.setPrice(medicine.getPrice());
        dto.setStockQuantity(medicine.getStockQuantity());
        dto.setUnit(medicine.getUnit());
        dto.setExpiryDate(medicine.getExpiryDate());
        dto.setPrescriptionRequired(medicine.getPrescriptionRequired());
        dto.setImageUrl(medicine.getImageUrl());
        dto.setIsActive(medicine.getIsActive());
        if (medicine.getMedicalShop() != null) {
            dto.setShopName(medicine.getMedicalShop().getName());
            dto.setShopId(medicine.getMedicalShop().getId());
        }
        return dto;
    }

    private Medicine convertToEntity(MedicineDTO dto) {
        Medicine medicine = new Medicine();
        medicine.setName(dto.getName());
        medicine.setGenericName(dto.getGenericName());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setDescription(dto.getDescription());
        medicine.setCategory(dto.getCategory());
        medicine.setPrice(dto.getPrice());
        medicine.setStockQuantity(dto.getStockQuantity());
        medicine.setUnit(dto.getUnit());
        medicine.setExpiryDate(dto.getExpiryDate());
        medicine.setPrescriptionRequired(dto.getPrescriptionRequired());
        medicine.setImageUrl(dto.getImageUrl());
        medicine.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        return medicine;
    }
}