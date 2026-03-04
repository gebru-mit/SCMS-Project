-- =============================================================================
-- SCMS Flyway V1: Foundation Layer (Identity & Security)
-- Tables: users, students, instructors, refresh_tokens, password_history
-- MySQL 8 compatible; additive only (no DROP).
-- =============================================================================

-- --------------------------------------------------------------------------
-- 1.1 USERS (Base identity table)
-- --------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
