package com.scms.core.course.domain;

/**
 * Course lifecycle status; values match DB constraint chk_courses_status.
 */
public enum CourseStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED,
    CANCELLED
}
