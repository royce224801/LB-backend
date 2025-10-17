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

import com.lifebridge.lifebridge_backend.dto.MedicalShopDTO;
import com.lifebridge.lifebridge_backend.service.MedicalShopService;

@RestController
@RequestMapping("/api/shops")
@CrossOrigin(origins = "*")
public class MedicalShopController {

    @Autowired
    private MedicalShopService shopService;

    @GetMapping
    public ResponseEntity<List<MedicalShopDTO>> getAllShops() {
        List<MedicalShopDTO> shops = shopService.getAllActiveShops();
        return ResponseEntity.ok(shops);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MedicalShopDTO>> searchShops(@RequestParam String query) {
        List<MedicalShopDTO> shops = shopService.searchShops(query);
        return ResponseEntity.ok(shops);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalShopDTO> getShopById(@PathVariable Long id) {
        Optional<MedicalShopDTO> shop = shopService.getShopById(id);
        return shop.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/register")
    public ResponseEntity<MedicalShopDTO> registerShop(
            @RequestBody MedicalShopDTO shopDTO,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            MedicalShopDTO registeredShop = shopService.registerShop(shopDTO, userEmail);
            return ResponseEntity.ok(registeredShop);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalShopDTO> updateShop(
            @PathVariable Long id,
            @RequestBody MedicalShopDTO shopDTO,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            MedicalShopDTO updatedShop = shopService.updateShop(id, shopDTO, userEmail);
            return ResponseEntity.ok(updatedShop);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShop(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String userEmail) {
        try {
            shopService.deleteShop(id, userEmail);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}