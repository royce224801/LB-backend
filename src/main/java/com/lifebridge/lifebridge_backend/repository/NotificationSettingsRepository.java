package com.lifebridge.lifebridge_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lifebridge.lifebridge_backend.entity.NotificationSettings;

@Repository
public interface NotificationSettingsRepository extends JpaRepository<NotificationSettings, Long> {
    
    Optional<NotificationSettings> findByUserId(Long userId);
    
    void deleteByUserId(Long userId);
}