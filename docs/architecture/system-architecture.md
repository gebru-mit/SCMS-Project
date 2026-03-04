---
title: SCMS System Architecture
system: Student & Course Management System (SCMS)
version: "1.0"
status: Draft
last_updated: 2026-02-17
---

# SCMS System Architecture

This document defines the **production-grade architecture** for the Student & Course Management System (SCMS), aligned with PRD v2.03 and the project’s governance rules. It is intended to be a long-lived reference for implementation and architectural decision-making.

## Table of Contents

- [1. Purpose & Audience](#1-purpose--audience)
- [2. Fixed Technology Stack](#2-fixed-technology-stack)
- [3. Architecture Governance](#3-architecture-governance)
  - [3.1 Phased implementation roadmap (mandatory)](#31-phased-implementation-roadmap-mandatory)
  - [3.2 Critical dependency direction (non-negotiable)](#32-critical-dependency-direction-non-negotiable)
  - [3.3 Four domain layers (explicit modeling)](#33-four-domain-layers-explicit-modeling)
  - [3.4 Allowed vs forbidden dependencies](#34-allowed-vs-forbidden-dependencies)
  - [3.5 How boundaries are enforced](#35-how-boundaries-are-enforced)
- [4. High-Level System Architecture](#4-high-level-system-architecture)
  - [4.1 Component diagram](#41-component-diagram)
  - [4.2 API boundary and ownership](#42-api-boundary-and-ownership)
- [5. Backend Architecture (Spring Boot)](#5-backend-architecture-spring-boot)
  - [5.1 Layering model](#51-layering-model)
  - [5.2 Feature-based package structure](#52-feature-based-package-structure)
  - [5.3 Module dependency diagram](#53-module-dependency-diagram)
  - [5.4 Dependency enforcement guidelines](#54-dependency-enforcement-guidelines)
- [6. Database Architecture & Schema Governance (MySQL + Flyway)](#6-database-architecture--schema-governance-mysql--flyway)
  - [6.1 Schema ownership boundaries](#61-schema-ownership-boundaries)
  - [6.2 Flyway migration governance](#62-flyway-migration-governance)
  - [6.3 Preventing schema drift](#63-preventing-schema-drift)
  - [6.4 Indexing & pagination requirements](#64-indexing--pagination-requirements)
- [7. Security Architecture (JWT + RBAC)](#7-security-architecture-jwt--rbac)
  - [7.1 JWT access + refresh flow](#71-jwt-access--refresh-flow)
  - [7.2 RBAC enforcement strategy](#72-rbac-enforcement-strategy)
  - [7.3 Experience layer read-only enforcement](#73-experience-layer-read-only-enforcement)
- [8. Scalability & Non-Functional Requirements](#8-scalability--non-functional-requirements)
  - [8.1 Stateless backend strategy](#81-stateless-backend-strategy)
  - [8.2 Redis caching strategy](#82-redis-caching-strategy)
  - [8.3 Reporting isolation](#83-reporting-isolation)
  - [8.4 Horizontal scaling approach](#84-horizontal-scaling-approach)
- [9. Key Data Flows](#9-key-data-flows)
  - [9.1 Login](#91-login)
  - [9.2 Enrollment](#92-enrollment)
  - [9.3 Assignment submission](#93-assignment-submission)
  - [9.4 Grade calculation](#94-grade-calculation)
  - [9.5 Dashboard reporting](#95-dashboard-reporting)
- [10. Frontend Architecture (React)](#10-frontend-architecture-react)
  - [10.1 Project structure](#101-project-structure)
  - [10.2 Redux Toolkit + React Query integration](#102-redux-toolkit--react-query-integration)
  - [10.3 Role-based rendering & protected routes](#103-role-based-rendering--protected-routes)
  - [10.4 Preventing cross-feature circular imports](#104-preventing-cross-feature-circular-imports)
- [11. Phased Delivery Guidance](#11-phased-delivery-guidance)
- [Appendix A: API Conventions](#appendix-a-api-conventions)
- [Appendix B: Glossary](#appendix-b-glossary)

---

## 1. Purpose & Audience

- **Onboarding**: Explain system boundaries, module responsibilities, and how to add features safely.
- **Architecture reviews**: Provide dependency rules and enforcement mechanisms.
- **Decision reference**: Capture “why” behind layering, schema ownership, and read-only Experience constraints.
- **Implementation guidance**: Show project structure and data flows for core use cases.

---

## 2. Fixed Technology Stack

| Concern | Technology | Notes |
|--------|------------|------|
| Frontend | React 18, TypeScript | Feature-oriented UI modules |
| Client state | Redux Toolkit | Auth + UI state |
| Server state | React Query | Caching, pagination, invalidation |
| Backend | Spring Boot 3, Java 17 | REST API |
| Security | Spring Security 6, JWT (access + refresh), RBAC | Method-level security |
| Database | MySQL 8 | Core source of truth |
| Cache | Redis | Token/session, caching, short-lived aggregates |
| Deployment | Docker, GitHub Actions | CI/CD pipeline + containerized runtime |

---

## 3. Architecture Governance

### 3.1 Phased implementation roadmap (mandatory)

SCMS must be implemented and shipped in strict dependency order:

| Phase | Layer | Modules | Why this order is enforced |
|------:|-------|---------|----------------------------|
| 1 | Foundation | Auth → Users | Identity + roles are foundational for all other access rules and ownership constraints |
| 2 | Academic Core | Courses → Enrollment | Enrollment depends on courses and user roles; course ownership must exist first |
| 3 | Academic Workflow | Assignments → Grades | Grades depend on enrollment and assignments; workflow assumes stable core |
| 4 | Experience | Reviews, Dashboards, Reports, Notifications | Read-only consumers; must not reshape core data model |

**How the architecture enforces ordering**

- **Code dependencies**: higher-phase packages may import lower-phase packages; the inverse is forbidden.
- **Schema dependencies**: Flyway migrations for later phases depend on tables created in earlier phases.
- **API contracts**: Experience layer aggregates via dedicated endpoints and/or views; it does not create new invariants in core tables.

### 3.2 Critical dependency direction (non-negotiable)

Dependency chain:

```
Auth → Users → Courses → Enrollment → Assignments → Grades
```

Experience modules (**Reviews, Dashboards, Reports, Notifications**):

- **Consume** core data via read models
- Must **not** drive schema changes in core
- Must **not** introduce backward dependencies
- Must **not** mutate core entities directly

### 3.3 Four domain layers (explicit modeling)

| Layer | Modules | Responsibilities | Owns tables (examples) | May depend on |
|-------|---------|------------------|------------------------|---------------|
| Foundation | Auth, Users | Identity, tokens, RBAC, user profiles | `users`, `students`, `instructors`, `refresh_tokens` | `common` only |
| Academic Core | Courses, Enrollment | Course lifecycle, catalog, enrollment workflows | `courses`, `enrollments`, `course_prerequisites` | Foundation |
| Academic Workflow | Assignments, Grades | Assignments, submissions, grading, weighted calcs | `assignments`, `assignment_submissions`, `grades` | Core + Foundation |
| Experience | Reviews, Dashboards, Reports, Notifications | UX aggregation, analytics, notifications | `reviews`, `notifications`, reporting views | Read-only on lower layers |

### 3.4 Allowed vs forbidden dependencies

**Allowed**

- Lower → higher: **never**
- Higher → lower: **yes**, but with constraints:
  - Experience can query lower layers **read-only**
  - Cross-layer writes must happen through the owning layer’s service API

**Forbidden (examples)**

- Any `foundation/*` package importing `core/*`, `workflow/*`, or `experience/*`
- Any `core/*` package importing `workflow/*` or `experience/*`
- Any core service that calls an Experience service
- Experience endpoints that update core tables (directly or via hidden service calls)

### 3.5 How boundaries are enforced

**Package/module level**

- **Feature-based packaging**: each module contains `controller`, `service`, `repository`, `dto`, `mapper`, `domain`.
- **ArchUnit tests (recommended)**: enforce “no imports from higher layers” and “Experience cannot use repositories of core”.
- **Visibility**: prefer package-private domain helpers; expose explicit service interfaces for cross-module collaboration.
- **Dependency inversion**: when a lower layer needs an abstraction, define it in the lower layer and implement it in the higher layer (rare; use carefully).

**Database/schema level**

- **Ownership**: only a module’s migrations modify that module’s tables.
- **Read-only roles**: Experience/reporting DB users are read-only for core schemas.
- **Views for reporting**: Experience can create views/materialized tables in its own schema, sourcing core tables via `SELECT`.

---

## 4. High-Level System Architecture

### 4.1 Component diagram

```text
┌─────────────────────────────────────────────────────────────────────────┐
│  Browser (React 18 + TS, Redux Toolkit + React Query)                    │
└────────────────────────────────┬────────────────────────────────────────┘
                                 │ HTTPS
                                 ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                         Load Balancer / Ingress                          │
└────────────────────────────────┬────────────────────────────────────────┘
                                 │
           ┌─────────────────────┼─────────────────────┐
           ▼                     ▼                     ▼
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│  SCMS API         │  │  SCMS API         │  │  SCMS API         │
│  (Spring Boot 3)  │  │  (Spring Boot 3)  │  │  (Spring Boot 3)…  │
└────────┬──────────┘  └────────┬──────────┘  └────────┬──────────┘
         │                     │                     │
         └─────────────────────┼─────────────────────┘
                               │
           ┌───────────────────┼───────────────────┐
           ▼                   ▼                   ▼
    ┌────────────┐      ┌────────────┐      ┌────────────────────┐
    │   Redis    │      │   MySQL    │      │   MySQL Read        │
    │ Tokens +   │      │  Primary   │      │   Replica           │
    │   Cache    │      │            │      │ (Reporting/Read-heavy)│
    └────────────┘      └────────────┘      └────────────────────┘
```

### 4.2 API boundary and ownership

| API Surface | Owner layer | Notes |
|------------|-------------|------|
| `/api/auth/*` | Foundation | Login, register, refresh, logout |
| `/api/users/*`, `/api/me` | Foundation | Profile CRUD, admin role assignment |
| `/api/courses/*` | Academic Core | Catalog, CRUD, search, pagination |
| `/api/enrollments/*` | Academic Core | Enrollment/workflow and validation |
| `/api/assignments/*`, `/api/submissions/*` | Academic Workflow | Assignments + submissions |
| `/api/grades/*` | Academic Workflow | Grade entry + calculations |
| `/api/reviews/*` | Experience | Writes only to `reviews` (owned table) |
| `/api/dashboards/*`, `/api/reports/*` | Experience | Read-only aggregation endpoints |
| `/api/notifications/*` | Experience | Writes only to `notifications` + preferences |

---

## 5. Backend Architecture (Spring Boot)

### 5.1 Layering model

**Standard request path**

```
Controller → Service → Domain → Repository
          ↘ DTO/Mapper ↗
```

- **Controller**: HTTP + validation + authentication/authorization annotations.
- **Service**: transactions, orchestration, business rules, invariants.
- **Domain**: entities + value objects; minimal framework leakage.
- **Repository**: persistence, query methods, paging.

### 5.2 Feature-based package structure

> Root package: `com.scms`

```text
com.scms/
  common/
    config/
    exception/
    util/
  security/
    JwtFilter.java
    SecurityConfig.java
    JwtService.java

  foundation/
    auth/
      controller/ service/ repository/ dto/ mapper/ domain/
    user/
      controller/ service/ repository/ dto/ mapper/ domain/

  core/
    course/
      controller/ service/ repository/ dto/ mapper/ domain/
    enrollment/
      controller/ service/ repository/ dto/ mapper/ domain/

  workflow/
    assignment/
      controller/ service/ repository/ dto/ mapper/ domain/
    grade/
      controller/ service/ repository/ dto/ mapper/ domain/

  experience/
    review/
      controller/ service/ repository/ dto/ mapper/ domain/
    dashboard/
      controller/ service/ dto/
    report/
      controller/ service/ dto/
    notification/
      controller/ service/ repository/ dto/ mapper/ domain/
```

### 5.3 Module dependency diagram

```text
                    ┌─────────────┐
                    │   common    │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │  security   │
                    └──────┬──────┘
                           │
          ┌────────────────┼────────────────┐
          │                │                │
    ┌─────▼─────┐   ┌──────▼──────┐
    │   auth    │   │    user     │   (foundation)
    └─────┬─────┘   └──────┬──────┘
          └────────────────┼────────────────┘
                           │
                    ┌──────▼──────┐
                    │   course     │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │ enrollment   │   (core)
                    └──────┬──────┘
                           │
          ┌────────────────┼────────────────┐
          │                │                │
    ┌─────▼─────┐   ┌──────▼──────┐
    │assignment │   │    grade    │   (workflow)
    └─────┬─────┘   └──────┬──────┘
          └────────────────┼────────────────┘
                           │
    ┌──────────┬──────────────┬──────────────┬──────────────┐
    │          │              │              │              │
┌───▼───┐ ┌────▼────┐   ┌─────▼─────┐   ┌─────▼─────┐
│review │ │dashboard│   │  report   │   │notification│  (experience)
└───────┘ └─────────┘   └───────────┘   └───────────┘
```

**Rule interpretation**

- Dependencies flow **downstream** from Foundation → Core → Workflow → Experience.
- Experience **must not** be depended upon by any other layer.

### 5.4 Dependency enforcement guidelines

**Recommended enforcement set**

- **ArchUnit tests** (in `src/test/java`) asserting:
  - `foundation..` does not depend on `core..`, `workflow..`, `experience..`
  - `core..` does not depend on `workflow..` or `experience..`
  - `workflow..` does not depend on `experience..`
  - `experience..` cannot use `core..repository..` (prefer dedicated query services/read models)
- **Service interfaces**:
  - Cross-module calls should go through explicit interfaces in `service/`.
  - Avoid using another module’s repositories directly.

---

## 6. Database Architecture & Schema Governance (MySQL + Flyway)

### 6.1 Schema ownership boundaries

| Table(s) | Owning layer/module | Other layers’ access |
|----------|----------------------|----------------------|
| `users`, `students`, `instructors`, `refresh_tokens`, `password_history` | Foundation | Read-only by others |
| `courses`, `course_prerequisites`, `enrollments` | Academic Core | Read-only by Workflow/Experience |
| `assignments`, `assignment_submissions`, `grades`, `grading_categories` | Academic Workflow | Read-only by Experience |
| `reviews`, `notifications`, `notification_preferences` | Experience | Owned + writable by Experience |
| Reporting views/tables (e.g., `v_enrollment_stats`) | Experience | Owned by Experience; sources core tables via `SELECT` |

### 6.2 Flyway migration governance

**Principles**

- Flyway is the **only** schema evolution mechanism in production.
- Migrations are **additive and owned** (a module may not alter another module’s tables).
- Migrations are ordered to mirror dependency order (Foundation → Core → Workflow → Experience).

**Recommended naming**

```text
src/main/resources/db/migration/
  V1__foundation_users.sql
  V2__foundation_students_instructors.sql
  V3__core_courses.sql
  V4__core_enrollments.sql
  V5__workflow_assignments_submissions.sql
  V6__workflow_grades.sql
  V7__experience_reviews.sql
  V8__experience_notifications.sql
  V9__experience_reporting_views.sql
```

### 6.3 Preventing schema drift

- **CI validation**: run Flyway `validate` and apply migrations on clean DB.
- **Disable Hibernate auto-DDL**: schema is not generated at runtime.
- **Checksums**: Flyway checksum mismatch blocks deployment.
- **Ownership review**: migrations touching core tables must be owned by the correct layer.

### 6.4 Indexing & pagination requirements

**Indexing baseline** (aligning to PRD performance targets)

- `users(email)` unique + index
- `users(role)`, `users(is_active)`
- `courses(course_code)` unique + index
- `courses(instructor_id)`, `courses(status)`, `courses(department)`
- `enrollments(student_id)`, `enrollments(course_id)`, `enrollments(status)`
- `grades(enrollment_id)`, `grades(assignment_id)`
- `assignments(course_id)`, `assignments(due_date)`

**Pagination**

- All list endpoints must support `page`, `size`, `sort` (server-enforced max size).

---

## 7. Security Architecture (JWT + RBAC)

### 7.1 JWT access + refresh flow

```text
  Client (Browser)              SCMS API                    Redis
        │                            │                         │
        │  POST /api/auth/login       │                         │
        │  (email, password)         │                         │
        │───────────────────────────>│                         │
        │                            │ Verify credentials      │
        │                            │ (BCrypt)                 │
        │                            │ Store refresh (TTL 7d)   │
        │                            │────────────────────────>│
        │  access JWT (15m)          │                         │
        │  + refresh (httpOnly cookie)│                         │
        │<───────────────────────────│                         │
        │                            │                         │
        │  GET /api/courses          │                         │
        │  Authorization: Bearer     │                         │
        │───────────────────────────>│ Validate JWT + RBAC     │
        │  200 OK (paged result)     │                         │
        │<───────────────────────────│                         │
        │                            │                         │
        │  POST /api/auth/refresh    │                         │
        │  (refresh token)           │                         │
        │───────────────────────────>│ Validate refresh token  │
        │                            │────────────────────────>│
        │  New access JWT            │                         │
        │  + rotated refresh token   │                         │
        │<───────────────────────────│                         │
```

### 7.2 RBAC enforcement strategy

**Layers of enforcement**

1. **Route-level**: protect endpoints by role.
2. **Method-level**: `@PreAuthorize` on service methods (preferred).
3. **Resource-level**: ownership checks (e.g., instructor owns course; student owns enrollment).

**Examples**

```java
@PreAuthorize("hasRole('ADMIN')")
public void assignRole(long userId, Role role) { ... }

@PreAuthorize("hasRole('INSTRUCTOR') and @courseSecurity.isInstructorOfCourse(authentication, #courseId)")
public void createAssignment(long courseId, AssignmentRequest req) { ... }
```

### 7.3 Experience layer read-only enforcement

Experience modules must never mutate core entities.

**Enforcement options**

- **Code**: Experience services that query core use `@Transactional(readOnly = true)`.
- **Database**: Run Experience reporting queries under a read-only DB user.
- **API design**: Dashboards/reports endpoints are `GET` only; no “hidden write” side effects.

---

## 8. Scalability & Non-Functional Requirements

Targets (from PRD): **10,000 concurrent users**, **≤ 500ms p95 API latency**, **≥ 99.9% uptime**.

### 8.1 Stateless backend strategy

- No server memory session affinity.
- JWT access tokens for request authentication.
- Refresh tokens stored/validated via Redis.

### 8.2 Redis caching strategy

| Cached object | Example | TTL | Notes |
|--------------|---------|-----|------|
| Auth/session | refresh token, token blacklist | 7 days / until expiry | Supports rotation + logout |
| Reference data | course catalog snapshots | 1–10 minutes | Invalidate on publish/update |
| Aggregations | dashboard summary | 30–120 seconds | Reduces repeated joins |

### 8.3 Reporting isolation

- Use **read replicas** for reporting-heavy queries (dashboards/reports).
- Prefer **views** owned by Experience for stable, optimized read models.
- Keep core transactional queries lean and indexed.

### 8.4 Horizontal scaling approach

- Multiple Spring Boot instances behind LB/Ingress.
- MySQL primary for writes; replicas for reads/reporting.
- Redis in HA mode/cluster for reliability.

---

## 9. Key Data Flows

### 9.1 Login

1. Client submits credentials to `/api/auth/login`.
2. Backend validates password (BCrypt).
3. Backend issues access token (short-lived) and refresh token (stored in Redis).
4. Client attaches access token to subsequent API calls.

### 9.2 Enrollment

1. Student calls `/api/enrollments` to enroll in a course.
2. Enrollment service validates:
   - course is published
   - capacity and waitlist rules
   - prerequisites + time conflicts
3. Enrollment record created with status (`ENROLLED` or `WAITLISTED`).

### 9.3 Assignment submission

1. Student calls `/api/assignments/{id}/submissions`.
2. Service validates:
   - student is enrolled (`enrollment_id`)
   - submission type (text/file/url)
   - due date and late policy
3. Submission is stored and linked to enrollment/assignment.

### 9.4 Grade calculation

1. Instructor enters grades via `/api/grades`.
2. Grade service validates:
   - instructor owns the course
   - enrollment exists and is valid
3. Grade persisted; grade history/audit recorded (per PRD).
4. Optional: publish event for notifications/dashboard refresh.

### 9.5 Dashboard reporting

1. Client calls `/api/dashboards/me`.
2. Experience layer loads pre-aggregated read models:
   - current enrollments, upcoming deadlines, recent grades
3. Response is cached briefly in Redis for high concurrency.

---

## 10. Frontend Architecture (React)

### 10.1 Project structure

```text
src/
  api/                 # HTTP client + endpoint wrappers
  features/            # Feature modules (auth, users, courses, ...)
  hooks/               # Cross-feature reusable hooks
  routes/              # Router + protected routes
  shared/              # Shared UI components + layout
  store/               # Redux store + slices (auth, ui)
  utils/               # Helpers (formatting, role utils)
```

Each `features/<feature>/` contains:

```text
components/ pages/ hooks/ api/ types.ts
```

### 10.2 Redux Toolkit + React Query integration

- **Redux Toolkit**: identity/session state (user, role, tokens), UI shell state.
- **React Query**: server state (courses, enrollments, assignments, grades, dashboards, reports).

Example pattern:

```ts
// React Query: server state
const { data, isLoading } = useQuery({
  queryKey: ["courses", params],
  queryFn: () => coursesApi.list(params),
  staleTime: 30_000,
});
```

### 10.3 Role-based rendering & protected routes

**Route protection**

- `ProtectedRoute`: requires authentication
- `RoleGuard`: requires role(s)

```tsx
<RoleGuard allowedRoles={["ADMIN", "INSTRUCTOR"]}>
  <CourseCreatePage />
</RoleGuard>
```

### 10.4 Preventing cross-feature circular imports

Rules:

- Features may import only from `shared/`, `api/`, `store/`, `hooks/`, `utils/`.
- Features must not import from other features directly.
- Shared components live in `shared/` (avoid “copy/paste UI” across features).

---

## 11. Phased Delivery Guidance

This section defines “no-regret decisions” that must be stable early to prevent refactors later.

- **Phase 1 (Auth → Users)**:
  - Finalize role model (`ADMIN`, `INSTRUCTOR`, `STUDENT`)
  - Token strategy (access + refresh) and refresh storage (Redis)
  - User identity schema and audit approach
- **Phase 2 (Courses → Enrollment)**:
  - Course status lifecycle and ownership rules
  - Enrollment states, waitlist, prerequisite modeling
  - Pagination/search conventions for catalog endpoints
- **Phase 3 (Assignments → Grades)**:
  - Submission types, storage approach, and audit requirements
  - Grade calculation rules and “final submission approval” workflow
- **Phase 4 (Experience)**:
  - Read-only aggregation patterns (views/endpoints)
  - Caching boundaries for dashboards and reports
  - Notification delivery + preference model

---

## Appendix A: API Conventions

**Endpoint conventions**

- Base: `/api`
- Versioning: `/api/v1` (recommended once endpoints stabilize)
- Pagination:
  - Request: `?page=0&size=25&sort=title,asc`
  - Response: `items[] + page metadata` (totalElements, totalPages, pageNumber, pageSize)

**Error model**

Return a consistent error shape:

```json
{
  "timestamp": "2026-02-17T10:00:00Z",
  "status": 403,
  "error": "FORBIDDEN",
  "message": "Insufficient permissions",
  "path": "/api/grades"
}
```

---

## Appendix B: Glossary

- **RBAC**: Role-Based Access Control (permissions derived from roles).
- **Access token**: Short-lived JWT used for API calls.
- **Refresh token**: Longer-lived token used to obtain new access tokens; stored/validated via Redis.
- **Schema ownership**: Rule that only a module may modify its own tables via Flyway migrations.
- **Experience layer**: Read-heavy UX features (dashboards/reports/notifications/reviews) that must not mutate core.

