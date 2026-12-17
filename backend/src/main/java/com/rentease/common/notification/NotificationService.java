package com.rentease.common.notification;

import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Creates and serves user-scoped in-app notifications.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notifyUser(UUID organizationId, UUID userId, String title, String message) {
        if (organizationId == null || userId == null) {
            return;
        }
        notificationRepository.save(new Notification(organizationId, userId, title, message));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listMyNotifications() {
        UUID userId = TenantContext.requireUserId();
        return notificationRepository.findTop30ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markRead(UUID notificationId) {
        UUID userId = TenantContext.requireUserId();
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllRead() {
        UUID userId = TenantContext.requireUserId();
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(userId);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getTitle(), n.getMessage(), n.isRead(), n.getCreatedAt());
    }

    public record NotificationResponse(
            UUID id,
            String title,
            String message,
            boolean read,
            Instant createdAt
    ) {
    }
}
