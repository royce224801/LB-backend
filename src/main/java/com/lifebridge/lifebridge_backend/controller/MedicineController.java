package com.lifebridge.lifebridge_backend.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lifebridge.lifebridge_backend.dto.MedicineDTO;
import com.lifebridge.lifebridge_backend.service.MedicineService;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public ResponseEntity<List<MedicineDTO>> getAllMedicines() {
        List<MedicineDTO> medicines = medicineService.getAllMedicines();
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MedicineDTO>> searchMedicines(@RequestParam String query) {
        List<MedicineDTO> medicines = medicineService.searchMedicines(query);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<MedicineDTO>> getMedicinesByCategory(@PathVariable String category) {
        List<MedicineDTO> medicines = medicineService.getMedicinesByCategory(category);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/shop/{shopId}")
    public ResponseEntity<List<MedicineDTO>> getMedicinesByShop(@PathVariable Long shopId) {
        List<MedicineDTO> medicines = medicineService.getMedicinesByShop(shopId);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicineDTO> getMedicineById(@PathVariable Long id) {
        Optional<MedicineDTO> medicine = medicineService.getMedicineById(id);
        return medicine.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<MedicineDTO> addMedicine(
            @RequestBody MedicineDTO medicineDTO,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            MedicineDTO savedMedicine = medicineService.addMedicine(medicineDTO, userEmail);
            return ResponseEntity.ok(savedMedicine);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicineDTO> updateMedicine(
            @PathVariable Long id,
            @RequestBody MedicineDTO medicineDTO,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            MedicineDTO updatedMedicine = medicineService.updateMedicine(id, medicineDTO, userEmail);
            return ResponseEntity.ok(updatedMedicine);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedicine(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            medicineService.deleteMedicine(id, userEmail);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}