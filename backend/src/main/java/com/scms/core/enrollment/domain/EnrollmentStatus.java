package com.scms.core.enrollment.domain;

/**
 * Enrollment status; values match DB constraint chk_enrollments_status.
 */
public enum EnrollmentStatus {
    PENDING,
    ENROLLED,
    WAITLISTED,
    WITHDRAWN,
    COMPLETED
}
