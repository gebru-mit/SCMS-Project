-- =============================================================================
-- SCMS Flyway V3: Academic Workflow Layer (Assignments & Grades)
-- Tables: assignments, grading_categories, assignment_submissions, grades
-- MySQL 8 compatible; FKs reference Core (courses, enrollments) only.
-- =============================================================================

-- --------------------------------------------------------------------------
-- 3.1 ASSIGNMENTS
-- --------------------------------------------------------------------------
CREATE TABLE assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
-- 3.2 GRADING_CATEGORIES (Weighted categories per course)
-- --------------------------------------------------------------------------
CREATE TABLE grading_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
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
