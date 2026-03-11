package com.scms.experience.notification.service;

import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.experience.notification.domain.Notification;
import com.scms.experience.notification.domain.NotificationChannel;
import com.scms.experience.notification.domain.NotificationPreference;
import com.scms.experience.notification.domain.NotificationType;
import com.scms.experience.notification.dto.NotificationPageResponse;
import com.scms.experience.notification.dto.NotificationPreferenceResponse;
import com.scms.experience.notification.dto.NotificationPreferenceUpdateRequest;
import com.scms.experience.notification.dto.NotificationResponse;
import com.scms.experience.notification.repository.NotificationPreferenceRepository;
import com.scms.experience.notification.repository.NotificationRepository;
import com.scms.foundation.user.domain.User;
import com.scms.foundation.user.repository.UserRepository;
import com.scms.foundation.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            NotificationPreferenceRepository preferenceRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Notification createTestNotificationForCurrentUser(NotificationType type, String title, String body) {
        Long userId = requireCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setReadAt(null);
        notification.setCreatedAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public NotificationPageResponse listMine(Pageable pageable) {
        Long userId = requireCurrentUserId();
        Page<Notification> page = notificationRepository.findAllByUser_Id(userId, pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public NotificationPageResponse listUnread(Pageable pageable) {
        Long userId = requireCurrentUserId();
        Page<Notification> page = notificationRepository.findAllByUser_IdAndReadAtIsNull(userId, pageable);
        return toPageResponse(page);
    }

    @Transactional
    public void markAsRead(Long id) {
        Long userId = requireCurrentUserId();
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only mark your own notifications as read");
        }
        notification.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationPreferenceResponse> getPreferences() {
        Long userId = requireCurrentUserId();
        List<NotificationPreference> prefs = preferenceRepository.findByUser_Id(userId);
        return prefs.stream()
                .map(p -> NotificationPreferenceResponse.builder()
                        .id(p.getId())
                        .channel(p.getChannel())
                        .notificationType(p.getNotificationType())
                        .enabled(p.getEnabled())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public NotificationPreferenceResponse savePreference(NotificationPreferenceUpdateRequest request) {
        Long userId = requireCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String type = request.getNotificationType() != null ? request.getNotificationType().trim() : "";
        if (type.isEmpty()) {
            throw new IllegalArgumentException("Notification type cannot be empty");
        }
        NotificationPreference pref = preferenceRepository
                .findByUser_IdAndChannelAndNotificationType(userId, request.getChannel(), type)
                .orElse(new NotificationPreference());
        if (pref.getId() == null) {
            pref.setUser(user);
            pref.setChannel(request.getChannel());
            pref.setNotificationType(type);
        }
        pref.setEnabled(request.getEnabled());
        pref = preferenceRepository.save(pref);
        return NotificationPreferenceResponse.builder()
                .id(pref.getId())
                .channel(pref.getChannel())
                .notificationType(pref.getNotificationType())
                .enabled(pref.getEnabled())
                .build();
    }

    private Long requireCurrentUserId() {
        Long userId = UserService.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("Authentication required");
        }
        return userId;
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .body(n.getBody())
                .readAt(n.getReadAt())
                .createdAt(n.getCreatedAt())
                .build();
    }

    private NotificationPageResponse toPageResponse(Page<Notification> page) {
        List<NotificationResponse> content = page.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return new NotificationPageResponse(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
