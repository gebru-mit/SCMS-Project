package com.scms.experience.notification.dto;

import com.scms.experience.notification.domain.NotificationChannel;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferenceUpdateRequest {

    @NotNull(message = "Channel is required")
    private NotificationChannel channel;

    @NotNull(message = "Notification type is required")
    private String notificationType;

    @NotNull(message = "Enabled flag is required")
    private Boolean enabled;
}
