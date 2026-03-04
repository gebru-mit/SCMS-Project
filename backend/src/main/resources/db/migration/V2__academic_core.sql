-- =============================================================================
-- SCMS Flyway V2: Academic Core Layer (Catalog & Enrollment)
-- Tables: courses, course_prerequisites, enrollments
-- MySQL 8 compatible; FKs reference Foundation only.
-- =============================================================================

-- --------------------------------------------------------------------------
-- 2.1 COURSES
-- --------------------------------------------------------------------------
CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
-- 2.2 COURSE_PREREQUISITES (Self-referencing many-to-many)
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
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
