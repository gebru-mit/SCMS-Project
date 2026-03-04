-- =============================================================================
-- SCMS Flyway V4: Experience Layer (Reviews & Notifications)
-- Tables: reviews, notifications, notification_preferences
-- MySQL 8 compatible; FKs reference Foundation (users, students) and Core (courses) only.
-- =============================================================================

-- --------------------------------------------------------------------------
-- 4.1 REVIEWS (Course reviews by students; one per student per course)
-- --------------------------------------------------------------------------
CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_reviews_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 4.2 NOTIFICATIONS (In-app / email; read status, archiving per PRD)
-- --------------------------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    body TEXT,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_notifications_type CHECK (
        type IN (
            'ASSIGNMENT_DEADLINE',
            'GRADE_POSTED',
            'ENROLLMENT_CONFIRMATION',
            'ENROLLMENT_WAITLIST',
            'SYSTEM_ANNOUNCEMENT',
            'COURSE_UPDATE',
            'OTHER'
        )
    ),
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 4.3 NOTIFICATION_PREFERENCES (User-configurable channels and types)
-- --------------------------------------------------------------------------
CREATE TABLE notification_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    channel VARCHAR(20) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    CONSTRAINT uq_notification_preferences_user_channel_type UNIQUE (user_id, channel, notification_type),
    CONSTRAINT chk_notification_preferences_channel CHECK (channel IN ('IN_APP', 'EMAIL')),
    CONSTRAINT fk_notification_preferences_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- Phase 4 indexes (Experience)
-- --------------------------------------------------------------------------
CREATE INDEX idx_reviews_course_id ON reviews(course_id);
CREATE INDEX idx_reviews_student_id ON reviews(student_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_read_at ON notifications(read_at);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
CREATE INDEX idx_notification_preferences_user_id ON notification_preferences(user_id);
