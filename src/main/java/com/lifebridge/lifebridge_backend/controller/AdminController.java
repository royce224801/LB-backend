package com.lifebridge.lifebridge_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lifebridge.lifebridge_backend.service.DataInitializationService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private DataInitializationService dataInitializationService;

    @PostMapping("/initialize-data")
    public ResponseEntity<String> initializeData() {
        try {
            dataInitializationService.initializeData();
            return ResponseEntity.ok("Sample data initialized successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Error initializing data: " + e.getMessage());
        }
    }

    @PostMapping("/reset-data")
    public ResponseEntity<String> resetData() {
        try {
            dataInitializationService.resetAndInitializeData();
            return ResponseEntity.ok("Database reset and sample data initialized successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Error resetting data: " + e.getMessage());
        }
    }
}