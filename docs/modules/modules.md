# SCMS Modules — Epics, Features & Sub-features

**Product:** Student and Course Management System (SCMS)  
**Purpose:** Canonical module breakdown for development, estimation, and phased implementation.  
**Audience:** Product, engineering, and delivery.

---

## Contents

| # | Module | Implementation Phase |
|---|--------|------------------------|
| 1 | [Auth](#1-auth) | Phase 1 – Foundation |
| 2 | [Users](#2-users) | Phase 1 – Foundation |
| 3 | [Courses](#3-courses) | Phase 2 – Academic Core |
| 4 | [Enrollment](#4-enrollment) | Phase 2 – Academic Core |
| 5 | [Assignments](#5-assignments) | Phase 3 – Academic Workflow |
| 6 | [Grades](#6-grades) | Phase 3 – Academic Workflow |
| 7 | [Reviews](#7-reviews) | Phase 4 – Experience & Insights |
| 8 | [Dashboards](#8-dashboards) | Phase 4 – Experience & Insights |
| 9 | [Reports](#9-reports) | Phase 4 – Experience & Insights |
| 10 | [Notifications](#10-notifications) | Phase 4 – Experience & Insights |

---

## 1. Auth

**Phase:** 1 – Foundation Layer  
**Epic:** Auth: Secure access & identity

### 1.1 User registration

| Sub-feature | Description |
|-------------|-------------|
| Email + password registration | Users register with email and password; credentials stored securely. |
| Email verification for activation | Account activation required via email link before full access. |

### 1.2 Login

| Sub-feature | Description |
|-------------|-------------|
| Email/password login | Authenticate with email and password; issue JWT (access + refresh). |
| "Remember Me" (30-day cookie) | Optional long-lived session via secure, HTTP-only cookie. |
| Invalid-credential error handling | Clear, safe error messages; no user enumeration. |

### 1.3 Session & password management

| Sub-feature | Description |
|-------------|-------------|
| Session expiry after 24h inactivity | Automatic session invalidation; refresh token flow for extension. |
| Password reset via email link | Time-limited link; invalidate after use. |
| Password rules | Minimum 8 characters; 1 uppercase, 1 lowercase, 1 number, 1 special character. |
| No reuse of last 5 passwords | Enforce on password change. |
| Lockout after 10 failed attempts (15 min) | Temporary lockout; clear messaging and optional admin unlock. |

### 1.4 Role-based access control (RBAC)

| Sub-feature | Description |
|-------------|-------------|
| Permission matrix enforcement | Admin / Instructor / Student permissions per PRD §5.1.2. |
| Role-appropriate UI and API access | Hide/disable UI and enforce same rules at API layer. |

---

## 2. Users

**Phase:** 1 – Foundation Layer  
**Epic:** Users: Profile & role management

### 2.1 User profile (CRUD)

| Sub-feature | Description |
|-------------|-------------|
| View/edit own profile | Users can view and update their own profile within role constraints. |
| Profile fields | First name, last name, email, phone, address, profile picture, bio. |
| Role-specific fields | **Student:** major, GPA, enrollment date, expected graduation. **Instructor:** department, office, hire date, office hours. **Admin:** department, position, start date. |

### 2.2 Profile assets

| Sub-feature | Description |
|-------------|-------------|
| Profile picture upload | Max 5MB; JPG/PNG; stored via defined file strategy. |
| Audit log for profile changes | All profile updates logged (who, when, what). |

### 2.3 Role assignment & permissions

| Sub-feature | Description |
|-------------|-------------|
| Assign role at user creation | Admin sets role when creating user; student/instructor extensions created as needed. |
| Change user roles | Admin can change role; guardrails for last admin. |
| Prevent removal of last admin | System prevents deactivating or demoting the last admin. |
| Immediate permission refresh on role change | Permissions and UI reflect new role without re-login (or require re-login per policy). |
| Role-appropriate UI only | UI shows only actions allowed for current role. |

---

## 3. Courses

**Phase:** 2 – Academic Core  
**Epic:** Courses: Lifecycle & catalog

### 3.1 Course lifecycle (CRUD)

| Sub-feature | Description |
|-------------|-------------|
| Create course (instructor/admin) | Instructors create courses they will teach; admins can create any course. |
| Required fields | Course code (unique), title, description, credits, department, level, max capacity. |
| Optional fields | Prerequisites, schedule, room, syllabus, learning objectives. |
| Statuses | Draft → Published → Archived, Cancelled. |
| Admin-only permanent delete | Only admin can permanently delete; instructors may archive/cancel per policy. |
| Notify enrolled students on published course updates | When course moves to Published or material changes, notify enrolled students. |

### 3.2 Course catalog & discovery

| Sub-feature | Description |
|-------------|-------------|
| Browse catalog | All roles can browse published courses. |
| Search | By keyword, department, instructor, course code. |
| Filters | Department, level, credits, instructor, schedule, availability. |
| Sort | Title, course code, instructor, enrollment count. |
| Pagination | 10 / 25 / 50 items per page. |

### 3.3 Syllabus & content

| Sub-feature | Description |
|-------------|-------------|
| Syllabus upload (PDF/DOCX) | Instructors attach syllabus document per course. |
| Course materials | Documents, links, videos, images; organized in folders/categories. |
| Course announcements | Course-level announcements; visible to enrolled students and instructors. |
| Access restricted | Materials and syllabus only for enrolled students and course instructors. |

---

## 4. Enrollment

**Phase:** 2 – Academic Core  
**Epic:** Enrollment: Enroll, waitlist & capacity

### 4.1 Enroll / withdraw

| Sub-feature | Description |
|-------------|-------------|
| Enroll in published courses | Students can enroll only in courses with status Published. |
| Validation | Prerequisites, capacity, and time conflicts checked before enrollment. |
| Statuses | Pending, Enrolled, Waitlisted, Withdrawn, Completed. |
| Withdraw before deadline | Self-service withdrawal within configured deadline. |
| Late withdrawal requires admin approval | After deadline, withdrawal request goes to admin for approval. |

### 4.2 Prerequisite & waitlist

| Sub-feature | Description |
|-------------|-------------|
| Prerequisite check (completed with min grade) | Enforce completion of prerequisite courses with minimum grade. |
| Prerequisite overrides | Instructor or admin can grant override; recorded for audit. |
| Waitlist FCFS | First-come, first-served order when course is at capacity. |
| Notify when spot available | Notify next waitlisted student when a spot opens. |
| Waitlist offer expiry (24h) | Offer to join expires after 24 hours if not accepted. |

### 4.3 Capacity

| Sub-feature | Description |
|-------------|-------------|
| Real-time enrollment count on catalog | Current enrollment shown on course listing (cached/updated on change). |
| Auto-close enrollment at capacity | No new enrollments when at max capacity; new requests go to waitlist. |
| Capacity override (admin/instructor) | Admin or course instructor can allow enrollment over capacity. |
| Capacity utilization reports | Reports showing fill rates and utilization by course/department. |

---

## 5. Assignments

**Phase:** 3 – Academic Workflow  
**Epic:** Assignments: Create, submit & track

### 5.1 Assignment creation

| Sub-feature | Description |
|-------------|-------------|
| Create assignments | Title, description, due date, max points, submission type. |
| Submission types | Text entry, file upload, URL, no submission. |
| File rules | Max 100MB; allowed types: PDF, DOC, DOCX, PPT, ZIP. |

### 5.2 Submission

| Sub-feature | Description |
|-------------|-------------|
| Submit before due date | Enrolled students can submit until due date/time. |
| Late submission flag and optional penalty | Late submissions marked; optional grade penalty configurable. |
| Submission history for audit | All submissions and versions retained for audit. |

### 5.3 Assignment visibility & access

| Sub-feature | Description |
|-------------|-------------|
| Assignments visible to enrolled students | Only enrolled students see and submit assignments. |
| Instructor view of submissions and status | Instructors see list of submissions, status, and late flag per student. |

---

## 6. Grades

**Phase:** 3 – Academic Workflow  
**Epic:** Grades: Entry, weights & feedback

### 6.1 Grade entry

| Sub-feature | Description |
|-------------|-------------|
| Enter grades per assignment | Instructor (or admin) enters grade per student per assignment. |
| Support points, percentage, letter grade | Multiple input formats; stored consistently. |

### 6.2 Weighted grading

| Sub-feature | Description |
|-------------|-------------|
| Weighted categories | e.g. Exams 40%, Homework 30%, Projects 30%. |
| Automatic final grade from weights | System computes final grade from category weights and assignment scores. |

### 6.3 Feedback & rubrics

| Sub-feature | Description |
|-------------|-------------|
| Text feedback on submissions | Instructor can add written feedback per submission. |
| Rubric-based grading (customizable criteria) | Optional rubric with criteria and points; grade from rubric. |
| Optional peer review | Selected assignments can use peer review. |
| Optional anonymous peer feedback | Peer feedback can be anonymous. |
| Feedback analytics | Aggregated view of common challenges or patterns (e.g. for instructors). |

### 6.4 Grade governance

| Sub-feature | Description |
|-------------|-------------|
| Grade change history | All grade changes logged (who, when, previous/new value). |
| Final grade submission with admin approval | Workflow for submitting final course grade; admin approval where required. |
| Grade distribution analytics for instructors | Charts/stats on grade distribution per assignment or course. |

---

## 7. Reviews

**Phase:** 4 – Experience & Insights  
**Epic:** Reviews: Course rating & moderation

### 7.1 Course reviews

| Sub-feature | Description |
|-------------|-------------|
| Submit review (1–5 stars, comment) | Students submit after course completion (enrollment status = Completed). |
| Edit review within 7 days | Student can edit own review within 7 days of submission. |
| Average rating on course page | Aggregate rating and count displayed on course catalog/detail. |

### 7.2 Moderation

| Sub-feature | Description |
|-------------|-------------|
| Admin: view/moderate/delete all reviews | Full visibility and moderation (edit/delete) over all reviews. |
| Instructor: respond to reviews for their courses | Instructors can post a response to reviews on courses they teach. |
| Students: view all reviews | Students can read all published reviews for discovery. |

---

## 8. Dashboards

**Phase:** 4 – Experience & Insights  
**Epic:** Dashboards: Role-specific home

### 8.1 Admin dashboard

| Sub-feature | Description |
|-------------|-------------|
| System health | Key health and availability metrics. |
| Recent user activity | Summary of recent logins, enrollments, or critical actions. |
| Enrollment stats | High-level enrollment counts and trends. |
| Pending approvals | List of items requiring admin approval (e.g. late withdrawals, overrides). |
| System notifications | Inbox or list of system-wide notifications. |

### 8.2 Instructor dashboard

| Sub-feature | Description |
|-------------|-------------|
| Assigned courses | List of courses taught by the instructor. |
| Upcoming assignments to grade | Assignments with pending submissions. |
| Student performance overview | Aggregate or per-course performance indicators. |
| Course review summary | Recent ratings and review counts for their courses. |
| Office hours | Display of configured office hours. |

### 8.3 Student dashboard

| Sub-feature | Description |
|-------------|-------------|
| Current enrollments | List of current courses. |
| Upcoming assignment deadlines | Assignments with due dates. |
| Recent grades | Recently posted grades. |
| Academic progress | Progress toward degree or completion (e.g. credits, GPA). |
| Course recommendations | Suggested courses (e.g. by department, level, or completion). |

---

## 9. Reports

**Phase:** 4 – Experience & Insights  
**Epic:** Reports: Analytics & compliance

### 9.1 Report categories

| Report type | Description |
|-------------|-------------|
| Enrollment reports | By department, course, instructor, demographic. |
| Performance reports | Grade distributions, success rates, trends over time. |
| Instructor reports | Workload, student evaluations, course ratings. |
| System usage reports | Active users, peak times, feature usage. |
| Compliance reports | FERPA, accessibility, data retention as required. |

---

## 10. Notifications

**Phase:** 4 – Experience & Insights  
**Epic:** Notifications: Alerts & preferences

### 10.1 Notification types

| Sub-feature | Description |
|-------------|-------------|
| Assignment deadlines | Reminders before or on due date. |
| Grade postings | When a grade is published for the student. |
| Enrollment confirmations | When enrollment or waitlist offer is confirmed. |
| System announcements | Institution-wide or role-based announcements. |

### 10.2 Delivery & preferences

| Sub-feature | Description |
|-------------|-------------|
| In-app notifications | Notification center or bell icon with list. |
| Email digest | Optional email summary (e.g. daily or weekly). |
| User-configurable preferences | Per-type and per-channel on/off. |

### 10.3 Lifecycle

| Sub-feature | Description |
|-------------|-------------|
| Read/unread status | Track whether user has seen the notification. |
| Auto-archive after 90 days | Notifications archived or purged after 90 days. |

---

## Phased implementation summary

| Phase | Name | Modules |
|-------|------|---------|
| **1** | Foundation Layer | Auth, Users (RBAC, core entities, Flyway baseline) |
| **2** | Academic Core | Courses, Enrollment (prerequisites, waitlist, capacity) |
| **3** | Academic Workflow | Assignments, Grades (submissions, weighted grading, feedback) |
| **4** | Experience & Insights | Reviews, Dashboards, Reports, Notifications |

Dependencies between phases: each phase builds on the previous; Phase 1 is required for all others. Within Phase 2, Courses precede Enrollment; within Phase 3, Assignments precede Grades (and Submissions). Phase 4 modules consume data from Phases 1–3 and do not change core domain schema.

---

*This document is the single source of truth for SCMS module breakdown. Update it when PRD scope or phased roadmap changes.*
