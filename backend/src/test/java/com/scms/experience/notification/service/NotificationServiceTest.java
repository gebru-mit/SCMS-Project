package com.scms.experience.notification.service;

import com.scms.common.exception.ForbiddenException;
import com.scms.common.exception.ResourceNotFoundException;
import com.scms.experience.notification.domain.Notification;
import com.scms.experience.notification.domain.NotificationPreference;
import com.scms.experience.notification.dto.NotificationPreferenceUpdateRequest;
import com.scms.experience.notification.repository.NotificationPreferenceRepository;
import com.scms.experience.notification.repository.NotificationRepository;
import com.scms.foundation.user.domain.User;
import com.scms.foundation.user.repository.UserRepository;
import com.scms.foundation.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private NotificationPreferenceRepository preferenceRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void markAsRead_shouldThrowWhenNotificationNotFound() {
        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> notificationService.markAsRead(99L));
        }
    }

    @Test
    void markAsRead_shouldThrowWhenNotificationOwnedByDifferentUser() {
        Notification notification = new Notification();
        User owner = new User();
        owner.setId(2L);
        notification.setUser(owner);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            when(notificationRepository.findById(5L)).thenReturn(Optional.of(notification));

            assertThrows(ForbiddenException.class, () -> notificationService.markAsRead(5L));
        }
    }

    @Test
    void savePreference_shouldThrowWhenNotificationTypeEmpty() {
        NotificationPreferenceUpdateRequest request = new NotificationPreferenceUpdateRequest();
        request.setNotificationType("  ");
        request.setEnabled(true);

        try (MockedStatic<UserService> userService = mockStatic(UserService.class)) {
            userService.when(UserService::getCurrentUserId).thenReturn(1L);

            User user = new User();
            user.setId(1L);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            assertThrows(IllegalArgumentException.class, () -> notificationService.savePreference(request));
        }
    }
}

