package com.scms.experience.notification.domain;

/**
 * Notification type; values match DB constraint chk_notifications_type.
 */
public enum NotificationType {
    ASSIGNMENT_DEADLINE,
    GRADE_POSTED,
    ENROLLMENT_CONFIRMATION,
    ENROLLMENT_WAITLIST,
    SYSTEM_ANNOUNCEMENT,
    COURSE_UPDATE,
    OTHER
}
