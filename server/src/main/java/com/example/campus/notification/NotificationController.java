package com.example.campus.notification;

import com.example.campus.api.ApiDtos.NotificationResponse;
import com.example.campus.common.ApiResponse;
import com.example.campus.common.CurrentUser;
import com.example.campus.user.UserEntity;
import jakarta.servlet.http.HttpSession;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository notificationRepository;
    private final CurrentUser currentUser;

    public NotificationController(NotificationRepository notificationRepository, CurrentUser currentUser) {
        this.notificationRepository = notificationRepository;
        this.currentUser = currentUser;
    }

    @GetMapping
    public ApiResponse<List<NotificationResponse>> list(HttpSession session) {
        UserEntity user = currentUser.require(session);
        return ApiResponse.ok(notificationRepository.findTop100ByUserIdOrderByIdDesc(user.getId()).stream()
            .map(item -> new NotificationResponse(item.getId(), item.getActivityId(), item.getMessage(),
                item.getCreatedAt(), item.getReadAt()))
            .toList());
    }

    @PostMapping("/read")
    @Transactional
    public ApiResponse<Void> markAllRead(HttpSession session) {
        UserEntity user = currentUser.require(session);
        LocalDateTime now = LocalDateTime.now();
        for (NotificationEntity item : notificationRepository.findAllByUserIdAndReadAtIsNull(user.getId())) {
            item.setReadAt(now);
        }
        return ApiResponse.ok();
    }
}
