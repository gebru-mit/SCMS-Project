-- ============================================================================
-- SCMS (Student and Course Management System) - Full Schema DDL
-- Version: 2.03
-- Aligned with: system-architecture.md (Phases & Domain Layering),
--               schema.sql (structures), PRD-full.md (§7.3)
--
-- Conventions:
--   - SQL-standard identity: BIGINT GENERATED ALWAYS AS IDENTITY
--   - Status/role: VARCHAR + CHECK (no vendor ENUMs)
--   - Foreign keys: ON DELETE CASCADE (except courses.instructor_id SET NULL)
--   - Indexes: As per architecture §6.4 for pagination and performance
--
-- Note: GENERATED ALWAYS AS IDENTITY is SQL standard (PostgreSQL, Oracle, etc.).
-- For MySQL 8, replace with BIGINT AUTO_INCREMENT and drop the GENERATED clause.
-- ============================================================================

-- --------------------------------------------------------------------------
-- CLEAN RE-RUN: Drop tables in reverse dependency order (Experience → Foundation)
-- --------------------------------------------------------------------------
DROP TABLE IF EXISTS notification_preferences;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS assignment_submissions;
DROP TABLE IF EXISTS grading_categories;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS course_prerequisites;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS password_history;
DROP TABLE IF EXISTS refresh_tokens;
DROP TABLE IF EXISTS instructors;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS users;

-- =============================================================================
-- PHASE 1: FOUNDATION LAYER (Identity & Security)
-- Domain: Auth, Users — tables: users, students, instructors, refresh_tokens, password_history
-- =============================================================================

-- --------------------------------------------------------------------------
-- 1.1 USERS (Base identity table)
-- --------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    profile_picture_url VARCHAR(500),
    phone_number VARCHAR(20),
    address TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'INSTRUCTOR', 'STUDENT'))
);

-- --------------------------------------------------------------------------
-- 1.2 STUDENTS (Extends users)
-- --------------------------------------------------------------------------
CREATE TABLE students (
    student_id BIGINT PRIMARY KEY,
    student_number VARCHAR(50) NOT NULL,
    enrollment_date DATE NOT NULL,
    expected_graduation DATE,
    major VARCHAR(100),
    minor VARCHAR(100),
    gpa DECIMAL(3,2) DEFAULT 0.00,
    total_credits_earned INT DEFAULT 0,
    CONSTRAINT uq_students_student_number UNIQUE (student_number),
    CONSTRAINT fk_students_user
        FOREIGN KEY (student_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 1.3 INSTRUCTORS (Extends users)
-- --------------------------------------------------------------------------
CREATE TABLE instructors (
    instructor_id BIGINT PRIMARY KEY,
    department VARCHAR(100),
    office_location VARCHAR(100),
    office_hours VARCHAR(100),
    hire_date DATE,
    CONSTRAINT fk_instructors_user
        FOREIGN KEY (instructor_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 1.4 REFRESH_TOKENS (JWT refresh token storage)
-- --------------------------------------------------------------------------
CREATE TABLE refresh_tokens (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 1.5 PASSWORD_HISTORY (Prevent reuse of last N passwords — PRD FRAUTH009)
-- --------------------------------------------------------------------------
CREATE TABLE password_history (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_password_history_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- Phase 1 indexes (Foundation)
-- --------------------------------------------------------------------------
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_is_active ON users(is_active);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);
CREATE INDEX idx_password_history_user_id ON password_history(user_id);

-- =============================================================================
-- PHASE 2: ACADEMIC CORE LAYER (Catalog & Enrollment)
-- Domain: Courses, Enrollment — tables: courses, course_prerequisites, enrollments
-- =============================================================================

-- --------------------------------------------------------------------------
-- 2.1 COURSES
-- --------------------------------------------------------------------------
CREATE TABLE courses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    credits INT NOT NULL,
    department VARCHAR(100),
    level VARCHAR(50),
    max_capacity INT NOT NULL,
    current_enrollment INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'DRAFT',
    instructor_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_courses_course_code UNIQUE (course_code),
    CONSTRAINT chk_courses_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED', 'CANCELLED')),
    CONSTRAINT fk_courses_instructor
        FOREIGN KEY (instructor_id)
        REFERENCES instructors(instructor_id)
        ON DELETE SET NULL
);

-- --------------------------------------------------------------------------
-- 2.2 COURSE_PREREQUISITES (Self-referencing many-to-many: course → prerequisite courses)
-- --------------------------------------------------------------------------
CREATE TABLE course_prerequisites (
    course_id BIGINT NOT NULL,
    prerequisite_course_id BIGINT NOT NULL,
    PRIMARY KEY (course_id, prerequisite_course_id),
    CONSTRAINT chk_course_prereq_no_self CHECK (course_id != prerequisite_course_id),
    CONSTRAINT fk_course_prereq_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_course_prereq_prerequisite
        FOREIGN KEY (prerequisite_course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 2.3 ENROLLMENTS (Junction: students ↔ courses)
-- --------------------------------------------------------------------------
CREATE TABLE enrollments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    enrollment_date DATE NOT NULL,
    CONSTRAINT uq_enrollments_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_enrollments_status CHECK (
        status IN ('PENDING', 'ENROLLED', 'WAITLISTED', 'WITHDRAWN', 'COMPLETED')
    ),
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- Phase 2 indexes (Academic Core)
-- --------------------------------------------------------------------------
CREATE INDEX idx_courses_course_code ON courses(course_code);
CREATE INDEX idx_courses_instructor_id ON courses(instructor_id);
CREATE INDEX idx_courses_status ON courses(status);
CREATE INDEX idx_courses_department ON courses(department);
CREATE INDEX idx_course_prerequisites_course_id ON course_prerequisites(course_id);
CREATE INDEX idx_course_prerequisites_prerequisite_course_id ON course_prerequisites(prerequisite_course_id);
CREATE INDEX idx_enrollments_student_id ON enrollments(student_id);
CREATE INDEX idx_enrollments_course_id ON enrollments(course_id);
CREATE INDEX idx_enrollments_status ON enrollments(status);

-- =============================================================================
-- PHASE 3: ACADEMIC WORKFLOW LAYER (Active Participation)
-- Domain: Assignments, Grades — tables: assignments, grading_categories, assignment_submissions, grades
-- =============================================================================

-- --------------------------------------------------------------------------
-- 3.1 ASSIGNMENTS
-- --------------------------------------------------------------------------
CREATE TABLE assignments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    max_points DECIMAL(5,2) NOT NULL,
    submission_type VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_assignments_submission_type CHECK (
        submission_type IN ('TEXT', 'FILE', 'URL', 'NONE')
    ),
    CONSTRAINT fk_assignments_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 3.2 GRADING_CATEGORIES (Weighted categories per course — e.g. Exams 40%, Homework 30%)
-- --------------------------------------------------------------------------
CREATE TABLE grading_categories (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    weight_percent DECIMAL(5,2) NOT NULL,
    display_order INT DEFAULT 0,
    CONSTRAINT chk_grading_categories_weight CHECK (weight_percent >= 0 AND weight_percent <= 100),
    CONSTRAINT fk_grading_categories_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 3.3 ASSIGNMENT_SUBMISSIONS (Per enrollment per assignment; history allowed)
-- --------------------------------------------------------------------------
CREATE TABLE assignment_submissions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    assignment_id BIGINT NOT NULL,
    content_text TEXT,
    file_url VARCHAR(500),
    submission_url VARCHAR(500),
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignment_submissions_enrollment
        FOREIGN KEY (enrollment_id)
        REFERENCES enrollments(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_assignment_submissions_assignment
        FOREIGN KEY (assignment_id)
        REFERENCES assignments(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 3.4 GRADES (Per enrollment, per assignment)
-- --------------------------------------------------------------------------
CREATE TABLE grades (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    assignment_id BIGINT NOT NULL,
    score DECIMAL(5,2) NOT NULL,
    letter_grade VARCHAR(2),
    feedback TEXT,
    graded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_grades_enrollment
        FOREIGN KEY (enrollment_id)
        REFERENCES enrollments(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_grades_assignment
        FOREIGN KEY (assignment_id)
        REFERENCES assignments(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- Phase 3 indexes (Academic Workflow)
-- --------------------------------------------------------------------------
CREATE INDEX idx_assignments_course_id ON assignments(course_id);
CREATE INDEX idx_assignments_due_date ON assignments(due_date);
CREATE INDEX idx_grading_categories_course_id ON grading_categories(course_id);
CREATE INDEX idx_assignment_submissions_enrollment_id ON assignment_submissions(enrollment_id);
CREATE INDEX idx_assignment_submissions_assignment_id ON assignment_submissions(assignment_id);
CREATE INDEX idx_grades_enrollment_id ON grades(enrollment_id);
CREATE INDEX idx_grades_assignment_id ON grades(assignment_id);

-- =============================================================================
-- PHASE 4: EXPERIENCE LAYER (Engagement & Read-Aggregates)
-- Domain: Reviews, Dashboards, Notifications — tables: reviews, notifications, notification_preferences
-- =============================================================================

-- --------------------------------------------------------------------------
-- 4.1 REVIEWS (Course reviews by students; one per student per course)
-- --------------------------------------------------------------------------
CREATE TABLE reviews (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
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
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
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
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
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

-- ============================================================================
-- END OF SCHEMA
-- ============================================================================
