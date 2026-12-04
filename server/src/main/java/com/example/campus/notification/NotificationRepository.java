package com.example.campus.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findTop100ByUserIdOrderByIdDesc(Long userId);
    long countByUserIdAndReadAtIsNull(Long userId);
    List<NotificationEntity> findAllByUserIdAndReadAtIsNull(Long userId);
}
