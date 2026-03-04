-- ============================================================================
-- SCMS (Student and Course Management System) - Full Target Schema
-- Version: 2.03
-- Aligned with PRD-full.md §7.3.3 (Complete SQL Schema)
-- Uses SQL-standard identity columns and VARCHAR + CHECK constraints instead
-- of vendor-specific ENUMs, for compatibility with MySQL 8+ and PostgreSQL.
-- ============================================================================

-- --------------------------------------------------------------------------
-- 1. USERS (Base Table)
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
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
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'INSTRUCTOR', 'STUDENT'))
);

-- --------------------------------------------------------------------------
-- 2. STUDENTS (Extends USERS)
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT PRIMARY KEY,
    student_number VARCHAR(50) NOT NULL UNIQUE,
    enrollment_date DATE NOT NULL,
    expected_graduation DATE,
    major VARCHAR(100),
    minor VARCHAR(100),
    gpa DECIMAL(3,2) DEFAULT 0.00,
    total_credits_earned INT DEFAULT 0,
    CONSTRAINT fk_students_user
        FOREIGN KEY (student_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- --------------------------------------------------------------------------
-- 3. INSTRUCTORS (Extends USERS)
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS instructors (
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
-- 4. COURSES
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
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
    CONSTRAINT chk_courses_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED', 'CANCELLED')),
    CONSTRAINT fk_courses_instructor
        FOREIGN KEY (instructor_id)
        REFERENCES instructors(instructor_id)
        ON DELETE SET NULL
);

-- --------------------------------------------------------------------------
-- 5. ENROLLMENTS (Junction: Students ↔ Courses)
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    enrollment_date DATE NOT NULL,
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id),
    CONSTRAINT chk_enrollment_status CHECK (
        status IN ('PENDING', 'ENROLLED', 'WAITLISTED', 'WITHDRAWN', 'COMPLETED')
    )
);

-- --------------------------------------------------------------------------
-- 6. ASSIGNMENTS
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS assignments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    max_points DECIMAL(5,2) NOT NULL,
    submission_type VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignments_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_submission_type CHECK (
        submission_type IN ('TEXT', 'FILE', 'URL', 'NONE')
    )
);

-- --------------------------------------------------------------------------
-- 7. GRADES (Per Enrollment, Per Assignment)
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS grades (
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
-- 8. REVIEWS (Course Reviews by Students)
-- --------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_student_course_review
        UNIQUE (student_id, course_id),
    CONSTRAINT chk_review_rating
        CHECK (rating BETWEEN 1 AND 5)
);

-- --------------------------------------------------------------------------
-- INDEXES (separate for portability across MySQL/PostgreSQL)
-- --------------------------------------------------------------------------

-- USERS
CREATE INDEX IF NOT EXISTS idx_users_email   ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role    ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_active  ON users(is_active);

-- COURSES
CREATE INDEX IF NOT EXISTS idx_courses_code       ON courses(course_code);
CREATE INDEX IF NOT EXISTS idx_courses_instructor ON courses(instructor_id);

-- ENROLLMENTS
CREATE INDEX IF NOT EXISTS idx_enrollments_student ON enrollments(student_id);
CREATE INDEX IF NOT EXISTS idx_enrollments_course  ON enrollments(course_id);
CREATE INDEX IF NOT EXISTS idx_enrollments_status  ON enrollments(status);

-- ASSIGNMENTS
CREATE INDEX IF NOT EXISTS idx_assignments_course ON assignments(course_id);

-- GRADES
CREATE INDEX IF NOT EXISTS idx_grades_enrollment ON grades(enrollment_id);
CREATE INDEX IF NOT EXISTS idx_grades_assignment ON grades(assignment_id);

-- REVIEWS
CREATE INDEX IF NOT EXISTS idx_reviews_course  ON reviews(course_id);
CREATE INDEX IF NOT EXISTS idx_reviews_student ON reviews(student_id);

-- ============================================================================
-- Notes:
-- - For PostgreSQL, GENERATED ALWAYS AS IDENTITY is supported on BIGINT.
-- - For older MySQL versions that lack IDENTITY, replace with AUTO_INCREMENT.
-- - ENUMs from the PRD are modeled as VARCHAR + CHECK for portability.
-- ============================================================================

