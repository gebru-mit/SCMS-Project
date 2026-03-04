package com.scms.experience.notification.domain;

/**
 * Notification delivery channel; values match DB constraint chk_notification_preferences_channel.
 */
public enum NotificationChannel {
    IN_APP,
    EMAIL
}
