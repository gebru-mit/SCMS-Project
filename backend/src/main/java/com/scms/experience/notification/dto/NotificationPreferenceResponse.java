package com.scms.experience.notification.dto;

import com.scms.experience.notification.domain.NotificationChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationPreferenceResponse {

    private Long id;
    private NotificationChannel channel;
    private String notificationType;
    private Boolean enabled;
}
