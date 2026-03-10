package com.scms.common.dev;

import com.scms.experience.notification.domain.Notification;
import com.scms.experience.notification.domain.NotificationType;
import com.scms.experience.notification.dto.NotificationResponse;
import com.scms.experience.notification.service.NotificationService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dev-only endpoints for seeding notifications to support smoke tests.
 */
@RestController
@RequestMapping("/api/dev/notifications")
@Profile("dev")
public class DevNotificationController {

    private final NotificationService notificationService;

    public DevNotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/seed")
    public ResponseEntity<NotificationResponse> seedNotificationForCurrentUser() {
        Notification notification = notificationService.createTestNotificationForCurrentUser(
                NotificationType.GRADE_POSTED,
                "Test notification",
                "This is a seeded test notification for smoke testing."
        );
        NotificationResponse response = NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .body(notification.getBody())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .build();
        return ResponseEntity.ok(response);
    }
}

