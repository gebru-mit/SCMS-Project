# CURSOR PROMPT PACK FOR THE STUDENT & COURSE MANAGEMENT SYSTEM (SCMS)

## Contents

| Section | Title |
|---------|-------|
| — | Executive Summary |
| SECTION 0 | Scaffold and initialize a project repository |
| | PROMPT 0.1 – prompt for Cursor ai to scaffold |
| | PROMPT 0.2 – Expected Repo Layout |
| SECTION 1 | PRD UNDERSTANDING & SCOPING |
| | PROMPT 1.1 – PRD SYSTEM UNDERSTANDING |
| | PROMPT 1.2 – FEATURE & EPIC BREAKDOWN |
| | PROMPT 1.3 – SCOPE VALIDATION |
| SECTION 2 | ARCHITECTURE & TECHNICAL DESIGN |
| | PROMPT 2.1 – SYSTEM ARCHITECTURE |
| | PROMPT 2.2 – BACKEND PROJECT STRUCTURE |
| | PROMPT 2.3 – FRONTEND PROJECT STRUCTURE |
| SECTION 3 | DATABASE & DOMAIN MODELING |
| | PROMPT 3.1 – JPA ENTITY DESIGN (SOURCE OF TRUTH) |
| | PROMPT 3.2 – DOMAIN MODEL REVIEW |
| | PROMPT 3.3 – FLYWAY MIGRATION GENERATION (FROM ENTITIES) |
| | PROMPT 3.4 – FLYWAY CONFIGURATION & ENFORCEMENT |
| | PROMPT 3.5 – ENTITY ↔ MIGRATION SYNCHRONIZATION |
| | PROMPT 3.6 – SCHEMA DRIFT DETECTION |
| | PROMPT 3.7 – DATABASE PERFORMANCE OPTIMIZATION |
| SECTION 4 | BACKEND DEVELOPMENT (SPRING BOOT) |
| | PROMPT 4.1 – AUTHENTICATION MODULE |
| | PROMPT 4.2 – USER MANAGEMENT MODULE |
| | PROMPT 4.3 – COURSE MANAGEMENT MODULE |
| | PROMPT 4.4 – ENROLLMENT MODULE |
| SECTION 5 | FRONTEND DEVELOPMENT (REACT) |
| | PROMPT 5.1 – AUTH UI & STATE |
| | PROMPT 5.2 – ROLE-BASED UI |
| | PROMPT 5.3 – COURSE UI |
| SECTION 6 | SECURITY & HARDENING |
| | PROMPT 6.1 – SECURITY AUDIT |
| SECTION 7 | TESTING |
| | PROMPT 7.1 – BACKEND TESTS |
| | PROMPT 7.2 – FRONTEND TESTS |
| SECTION 8 | PERFORMANCE & NFRs |
| | PROMPT 8.1 – NFR VALIDATION |
| SECTION 9 | DEVOPS & DEPLOYMENT |
| | PROMPT 9.1 – CI/CD PIPELINE |
| | PROMPT 9.2 – DOCKERIZATION |
| SECTION 10 | DOCUMENTATION & HANDOVER |
| | PROMPT 10.1 – TECHNICAL DOCUMENTATION |
| SECTION 11 | Recommended Mode per SECTIONS (for my confidence) |

---

## Executive Summary

The Cursor Prompt Pack for the Student and Course Management System (SCMS) is a structured, AI-assisted development guide designed to help developers efficiently translate the SCMS Product Requirements Document (PRD) into a production-ready software system. It provides a clear, phase-by-phase workflow that aligns technical implementation with business goals, user roles, functional requirements, and non-functional constraints. By organizing development activities around carefully crafted prompts, the pack ensures consistency in architecture, code quality, security, and scalability across the entire system.

This prompt pack also serves as a practical onboarding and execution tool for new developers joining the project. Without needing to read the full PRD or explore the entire codebase, a developer can use the prompts to understand system architecture, development standards, and implementation patterns. When used inside Cursor AI, the prompts guide developers through analysis, design, coding, testing, optimization, deployment, and documentation, making the development process repeatable, maintainable, and aligned with long-term project objectives.

Bbb

Below is a ready-to-use Cursor Prompt Pack you can copy-paste into a single file (for example:
cursor-prompts-scms.txt or SCMS_Cursor_Prompt_Pack.md).
This is written as a clean prompt library, not explanations — exactly how senior devs actually use Cursor day-to-day.

---

## CURSOR PROMPT PACK — STUDENT & COURSE MANAGEMENT SYSTEM (SCMS)

Use these prompts directly inside Cursor (Cmd/Ctrl + K).
Each prompt assumes the SCMS PRD is open or available in the repo.

---

## SECTION 0: scaffold and initialize a project repository

### PROMPT 0.1 – prompt for Cursor ai to scaffold

the following is a prompt for Cursor ai to scaffold and initialize a project repository.
You are my repo setup assistant.
Goal: Create SCMS project structure based on PRD v2.03.
Task:

- Create /backend with Spring Boot starter
- Create /frontend with React + TypeScript starter
- Create /database with initial schema.sql
- Create /docs with PRD.md (import content from uploaded PRD)
- Add README.md describing SCMS goals
- Add a root-level .gitignore file that covers:
  * Java/Spring Boot (ignore target/, *.class, *.jar, *.war, *.log)
  * Node/React (ignore node_modules/, build/, dist/, .env, npm-debug.log*, yarn-debug.log*, yarn-error.log*)
  * Common IDE/editor files (.idea/, .vscode/, *.swp, *.swo, *.DS_Store)
  * OS-specific files (Thumbs.db)

### PROMPT 0.2 – Expected Repo Layout

```
SCMS-Project/
├── backend/
│   └── (Spring Boot starter files)
├── frontend/
│   └── (React + TypeScript starter files)
├── database/
│   └── schema.sql
├── docs/
│   └── PRD.md
├── README.md
└── .gitignore   <-- combined rules for backend + frontend
```

---

## SECTION 1: PRD UNDERSTANDING & SCOPING

### PROMPT 1.1 – PRD SYSTEM UNDERSTANDING

You are a senior software architect.
Analyze the SCMS Product Requirements Document and explain:

1. Core business goals
2. Primary user roles and responsibilities
3. Major functional modules
4. Critical non-functional requirements
5. High-risk or complex areas from an engineering perspective

Be concise, technical, and opinionated.

### PROMPT 1.2 – FEATURE & EPIC BREAKDOWN

From the SCMS PRD, decompose the system into:

- Epics
- Features
- Sub-features

Group them by module:
Auth, Users, Courses, Enrollment, Assignments, Grades, Reviews, Dashboards, Reports, Notifications.

Output should be suitable for Jira or GitHub Projects.

### PROMPT 1.3 – STRATEGIC SCOPE VALIDATION & PHASED EXECUTION

You are a senior software architect and delivery strategist.
Review the SCMS PRD and perform a strategic scope validation.
1.Identify:
- Implicit requirements not explicitly stated
- Features that introduce architectural risk
- High-complexity modules
- Cross-module dependencies
- Hidden technical constraints
2.Do NOT reduce scope.
Instead:
3.Design a phased implementation roadmap that:
- Preserves the complete PRD scope
- Implements all core modules step by step
- Minimizes refactoring risk
- Respects dependency ordering
- Ensures database and RBAC stability from the beginning

4.Define clear execution phases such as:

Phase 1 – Foundation Layer
(Auth, Users, RBAC, Core Entities, Flyway Baseline)
Phase 2 – Academic Core
(Courses, Enrollment, Ownership validation, Capacity logic)
Phase 3 – Academic Workflow
(Assignments, Submissions, Grades)
Phase 4 – Experience & Insights
(Dashboards, Reviews, Reports, Notifications)
5.For each phase provide:
- Modules implemented
- Why this order is correct
- Dependencies satisfied
- Risk level
- Validation checkpoints
6.Highlight any module that must be fully designed upfront (even if implemented later) to avoid schema redesign.
Be technical, structured, and opinionated.

---

## SECTION 2: ARCHITECTURE & TECHNICAL DESIGN

### PROMPT 2.1 – SYSTEM ARCHITECTURE

Design a production-ready architecture for SCMS using:

- Frontend: React 18 + TypeScript + Redux Toolkit + React Query
- Backend: Spring Boot 3 + Java 17
- Database: MySQL 8
- Security: JWT + RBAC
- Caching: Redis
- Deployment: Docker + GitHub Actions

Include:

- High-level architecture
- Backend layering
- Frontend folder structure
- Data flow
- Scalability strategy for 10,000 concurrent users

### PROMPT 2.2 – BACKEND PROJECT STRUCTURE

Propose a clean Spring Boot project structure for SCMS.

Follow:

- Domain-driven design principles
- Separation of controller, service, repository, security
- Feature-based packaging

Explain why each package exists.

### PROMPT 2.3 – FRONTEND PROJECT STRUCTURE

Design a scalable React + TypeScript folder structure for SCMS.

Include:

- Feature-based modules
- Shared UI components
- Auth and RBAC handling
- API layer organization

---

## SECTION 3: DATABASE & DOMAIN MODELING

### PROMPT 3.1 – JPA ENTITY DESIGN (SOURCE OF TRUTH)

You are a senior backend architect.
Design Spring Boot JPA entities strictly based on the SCMS PRD section 7.3.2 (Core Tables).

Rules:

- Each entity must map directly to the PRD specification
- Correct relationships and cardinality (@OneToOne, @OneToMany, @ManyToMany)
- Use enums for roles, statuses, and submission types
- Include audit fields where required
- Apply sensible fetch strategies and cascade rules
- Use Lombok annotations
- Do NOT generate SQL or Flyway scripts yet

Generate entities one by one, starting with Users, Students, and Instructors.

Requirements:

- Correct relationships and cardinality
- Lombok annotations
- Enums for roles and statuses
- Audit fields where appropriate
- Sensible fetch strategies

### PROMPT 3.2 – DOMAIN MODEL REVIEW

Review the generated JPA entities and validate:

- Full compliance with PRD section 7.3.2
- Referential integrity and ownership boundaries
- ORM performance risks (N+1 queries, eager loading issues)
- Correct cascade and fetch type usage
- Absence of circular dependencies

Flag any deviations or improvements required.
Suggest improvements if necessary.

### PROMPT 3.3 – FLYWAY MIGRATION GENERATION (FROM ENTITIES)

Based on the approved JPA entities, generate Flyway SQL migration scripts for MySQL 8.

Requirements:

- Create an initial migration named V1__initial_schema.sql
- Include tables, constraints, indexes, and enums
- Foreign keys must match entity relationships exactly
- Follow Flyway naming and versioning conventions
- Do NOT rely on Hibernate auto-DDL
- Output clean, production-ready SQL only

### PROMPT 3.4 – FLYWAY CONFIGURATION & ENFORCEMENT

Configure Flyway for a Spring Boot 3 application.

Include:

- application.yml configuration
- Recommended settings for dev, test, and production
- Disabling Hibernate schema auto-generation
- Flyway validation and baseline strategy
- Best practices for CI/CD environments

### PROMPT 3.5 – ENTITY ↔ MIGRATION SYNCHRONIZATION

A change has been made to one or more JPA entities.

1. Identify the exact schema impact (new table, column, index, constraint)
2. Generate the next Flyway migration following best practices
3. Ensure backward compatibility where possible
4. Validate the migration against existing data

Produce the next Flyway migration script.

### PROMPT 3.6 – SCHEMA DRIFT DETECTION

Compare the current JPA entities with existing Flyway migrations.

Identify:

- Schema drift
- Missing or inconsistent migrations
- Unsafe or destructive changes

Recommend corrective actions to restore alignment.

### PROMPT 3.7 – DATABASE PERFORMANCE OPTIMIZATION

Analyze the SCMS database schema and entity mappings.

Recommend:

- Index improvements
- Query optimization strategies
- Read vs write separation
- Reporting and analytics performance enhancements

Ensure recommendations align with PRD non-functional requirements.

---

## SECTION 4: BACKEND DEVELOPMENT (SPRING BOOT)

### PROMPT 4.1 – AUTHENTICATION MODULE

Implement the Authentication & Authorization module for SCMS.

Include:

- JWT access and refresh tokens
- Spring Security 6 configuration
- BCrypt password hashing
- Login, registration, refresh, logout
- Global exception handling
- Role-based access control

Generate production-ready code.

### PROMPT 4.2 – USER MANAGEMENT MODULE

Implement the User Management module.

Requirements:

- Profile CRUD
- Role assignment (Admin only)
- Audit logging of profile changes
- Role-based access enforcement

Follow clean architecture principles.

### PROMPT 4.3 – COURSE MANAGEMENT MODULE

Implement the Course Management module.

Include:

- CRUD operations
- Course status transitions
- Instructor ownership validation
- Pagination, filtering, sorting
- Notification triggers on publish/update

### PROMPT 4.4 – ENROLLMENT MODULE

Implement the Enrollment Management module.

Include:

- Enrollment and withdrawal workflows
- Capacity checks
- Prerequisite validation
- Waitlist logic with auto-promotion
- Transactional safety

### PROMPT 4.5 – ASSIGNMENTS & GRADES

Implement Assignment and Grade Management.

Include:

- Assignment creation
- Submission handling
- Weighted grade calculations
- Grade history tracking
- Final grade approval workflow

---

## SECTION 5: FRONTEND DEVELOPMENT (REACT)

### PROMPT 5.1 – AUTH UI & STATE

Implement frontend authentication flow.

Include:

- Login and registration pages
- JWT handling
- Protected routes
- Redux Toolkit auth slice
- Token refresh handling

### PROMPT 5.2 – ROLE-BASED UI

Implement role-based UI rendering for SCMS.

Ensure:

- Admin, Instructor, Student see only permitted actions
- Unauthorized UI elements are hidden
- API authorization failures are handled gracefully

### PROMPT 5.3 – COURSE UI

Create Course Management UI.

Include:

- Course catalog
- Course detail page
- Create/Edit forms
- Loading, error, and empty states
- Responsive design

---

## SECTION 6: SECURITY & HARDENING

### PROMPT 6.1 – SECURITY AUDIT

Perform a security audit of the SCMS codebase.

Check for:

- Missing authorization checks
- IDOR vulnerabilities
- JWT misconfiguration
- Input validation gaps
- XSS and CSRF risks

Provide concrete fixes.

---

## SECTION 7: TESTING

### PROMPT 7.1 – BACKEND TESTS

Generate JUnit 5 and Mockito tests for:

- Authentication flows
- Enrollment rules
- Grade calculation logic

Focus on business rules from the PRD.

### PROMPT 7.2 – FRONTEND TESTS

Generate React Testing Library tests for:

- Role-based rendering
- Form validation
- API error handling

---

## SECTION 8: PERFORMANCE & NFRs

### PROMPT 8.1 – NFR VALIDATION

Evaluate SCMS against its non-functional requirements.

Analyze:

- API response times
- Database performance
- Caching opportunities
- Scalability risks

Recommend optimizations.

---

## SECTION 9: DEVOPS & DEPLOYMENT

### PROMPT 9.1 – CI/CD PIPELINE

Create a GitHub Actions CI/CD pipeline for SCMS.

Include:

- Backend build & test
- Frontend build
- Docker image creation
- Environment-based configuration
- Secure secret handling

### PROMPT 9.2 – DOCKERIZATION

Create Docker and Docker Compose configurations for SCMS.

Include:

- Backend
- Frontend
- MySQL
- Redis

Follow production best practices.

---

## SECTION 10: DOCUMENTATION & HANDOVER

### PROMPT 10.1 – TECHNICAL DOCUMENTATION

Generate complete technical documentation for SCMS.
Include:

- System overview
- Architecture
- API summary
- Database model explanation
- Deployment guide

---

## SECTION 11: Recommended Mode per SECTIONS (for my confidence)

| Section | Cursor Mode |
|---------|-------------|
| SECTION 0 – Scaffold | Agent |
| SECTION 1 – PRD Understanding & Scoping | ASK ✅ |
| SECTION 2 – Architecture & Design | ASK → Agent |
| SECTION 3 – Database & Domain | ASK → Agent |
| SECTION 4 – Backend Dev | Agent |
| SECTION 5 – Frontend Dev | Agent |
| SECTION 6 – Security Audit | ASK |
| SECTION 7 – Testing | Agent |
| SECTION 8 – Performance | ASK |
| SECTION 9 – DevOps | Agent |
| SECTION 10 – Documentation | Agent |

Target audience: new developers and DevOps engineers.

**Mental model to keep forever**

- SECTION 0 → Creates space
- SECTION 1 → Creates clarity
- SECTION 2 → Creates structure
- SECTION 3 → Creates truth
- SECTION 4+ → Creates code

---

## END OF CURSOR PROMPT PACK

If you want next, I can:

- Turn this into a printable PDF
- Create a module-by-module Cursor workflow
- Simulate one full feature built using these prompts
- Adapt it for MEAN stack or microservices

Just tell me the next move 🚀

Bbb

bbb
