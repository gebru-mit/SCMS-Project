# Product Requirements Document (PRD)
# Student and Course Management System (SCMS) — v2.03

*This document summarizes the SCMS product requirements. For the full authoritative PRD, see the source document: `PRD of Student and Course Management System (SCMS) v 2.03.docx`.*

---

## 1. Overview

**Product Name:** Student and Course Management System (SCMS)  
**Version:** 2.03  
**Purpose:** A system to manage students, courses, and enrollments for educational institutions.

---

## 2. Goals and Objectives

- **Centralized management** of students and courses in one application.
- **Enrollment management** so students can be enrolled in courses and grades recorded.
- **REST API backend** (Spring Boot) for reliability and integration.
- **Modern web frontend** (React + TypeScript) for a responsive user experience.
- **Clear data model** with students, courses, and enrollments, stored in a relational database.

---

## 3. Scope

### In scope
- Student CRUD (create, read, update, delete).
- Course CRUD.
- Enrollment of students in courses (with optional grade).
- API for all operations.
- Web UI for viewing and managing data.

### Out of scope (for initial release)
- Authentication/authorization (can be added later).
- Reporting and analytics (can be added later).
- Bulk import/export (can be added later).

---

## 4. Core Entities

| Entity      | Description |
|------------|-------------|
| **Student** | Person with first name, last name, email, date of birth. |
| **Course**  | Offering with code, title, description, credits. |
| **Enrollment** | Link between a student and a course, with optional grade and enrollment date. |

---

## 5. Technical Stack

| Layer     | Technology |
|----------|------------|
| Backend  | Spring Boot (Java 17+), Spring Web, Spring Data JPA |
| Frontend | React, TypeScript, Vite |
| Database | Relational DB (e.g. H2 for dev, PostgreSQL/MySQL for production); schema in `/database/schema.sql` |

---

## 6. Project Structure

```
SCMS-Project/
├── backend/     # Spring Boot API
├── frontend/    # React + TypeScript app
├── database/    # SQL schema and migrations
├── docs/        # PRD and other documentation
└── README.md
```

---

## 7. Success Criteria

- Backend starts and exposes REST endpoints for students, courses, and enrollments.
- Frontend runs and can call the API (via proxy or CORS).
- Database schema can be applied to create tables; application runs against that schema.
- Documentation (README, PRD) clearly describes goals and setup.

---

*End of PRD summary. Sync with the .docx source for any version-specific or detailed requirements.*
