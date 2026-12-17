package com.rentease.common.notification;

import com.rentease.common.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * In-app notification endpoints for authenticated users.
 */
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<NotificationService.NotificationResponse>> list() {
        return ApiResponse.ok(notificationService.listMyNotifications());
    }

    @PatchMapping("/{notificationId}/read")
    public ApiResponse<NotificationService.NotificationResponse> markRead(@PathVariable UUID notificationId) {
        return ApiResponse.ok(notificationService.markRead(notificationId));
    }

    @PatchMapping("/read-all")
    public ApiResponse<Void> markAllRead() {
        notificationService.markAllRead();
        return ApiResponse.ok("All notifications marked as read", null);
    }
}
