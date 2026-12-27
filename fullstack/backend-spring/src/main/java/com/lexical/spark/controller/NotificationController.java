package com.lexical.spark.controller;

import com.lexical.spark.entity.Notification;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.NotificationRepository;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.util.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(Authentication authentication) {
        Long userId = requireUserId(authentication);
        List<Notification> notifications = repository.findByUserIdOrderByCreatedAtDesc(userId);
        return ApiResponse.success(Map.of(
                "list", notifications,
                "unread", repository.countByUserIdAndIsRead(userId, 0)
        ));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<Notification> markRead(@PathVariable Long id, Authentication authentication) {
        Long userId = requireUserId(authentication);
        Notification notification = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> BusinessException.notFound("通知不存在"));
        notification.setIsRead(1);
        notification.setReadAt(LocalDateTime.now());
        return ApiResponse.success(repository.save(notification));
    }

    @PatchMapping("/read-all")
    @Transactional
    public ApiResponse<Map<String, Integer>> markAllRead(Authentication authentication) {
        Long userId = requireUserId(authentication);
        List<Notification> notifications = repository.findByUserIdOrderByCreatedAtDesc(userId);
        int updated = 0;
        for (Notification notification : notifications) {
            if (notification.getIsRead() == 0) {
                notification.setIsRead(1);
                notification.setReadAt(LocalDateTime.now());
                updated++;
            }
        }
        repository.saveAll(notifications);
        return ApiResponse.success(Map.of("updated", updated));
    }

    private Long requireUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthPrincipal principal)) {
            throw BusinessException.unauthorized("未登录");
        }
        return principal.getId();
    }
}
