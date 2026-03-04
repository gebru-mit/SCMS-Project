# SCMS — Student and Course Management System

SCMS is a full-stack academic management platform for educational institutions. It manages **users** (administrators, instructors, students), **courses**, **enrollments**, **assignments**, **grades**, and **course reviews** with **role-based access control** and analytics. The system is specified in [docs/PRD.md](docs/PRD.md) (SCMS PRD v2.03).

---

## Product overview

SCMS provides:

- **Authentication & authorization** — Email/password login, JWT-based sessions, and RBAC for **Admin**, **Instructor**, and **Student**.
- **Core user management** — Profiles with role-specific fields (e.g. student major/GPA, instructor department/office hours), profile pictures, and audit logging.
- **Course management** — Course lifecycle (Draft / Published / Archived / Cancelled), catalog browse, search & filter, and syllabus/content management.
- **Enrollment management** — Enrollment and withdrawal workflows, status (Pending / Enrolled / Waitlisted / Withdrawn / Completed), prerequisite validation, and waitlist/capacity tracking.
- **Assignments & grades** — Assignment creation and submission tracking, weighted grading, grade history, final grade calculation, and rubric/feedback support.
- **Reviews & feedback** — Course rating and review system (1–5 stars) with editable review window.
- **Dashboards & reporting** — Role-specific dashboards and administrative reports (enrollment, performance, instructor, usage, compliance).
- **Notifications** — In-app and email-style notifications for deadlines, grade postings, enrollment events, and system announcements.

**Primary personas:** **Administrator** (configuration, user/role management, reporting, compliance), **Instructor** (courses, assignments, grading, communication), **Student** (enrollment, submissions, grades, feedback). See [docs/PRD.md](docs/PRD.md) §4 for full personas.

---

## Goals and key outcomes

Aligned with [docs/PRD.md](docs/PRD.md) §2.2 and §2.3:

- **Centralize** all student, instructor, course, and enrollment data.
- **Reduce manual workload** for admins and instructors (target ~60% reduction).
- **Secure RBAC** so each role sees only appropriate data and actions.
- **Improve transparency and communication** (enrollments, grades, feedback).
- **Enable analytics and reporting** for institutional decisions.

| Metric | Target |
|--------|--------|
| System uptime | ≥ 99.9% |
| Page load time | ≤ 3 s |
| API response (95th %ile) | ≤ 500 ms |
| Concurrent users | 10,000 |
| User satisfaction | ≥ 4/5 |

Full metrics in [docs/PRD.md](docs/PRD.md) §2.3 and §6.1.

---

## Architecture & tech stack (high level)

Per [docs/PRD.md](docs/PRD.md) §7: layered, API-first design.

| Layer | Key technologies |
|-------|------------------|
| **Backend** | Spring Boot 3.x, Java 17+, Spring Security, JWT, Spring Data JPA, MySQL driver, Jakarta Validation, Spring Doc OpenAPI, Maven, JUnit 5, Logback |
| **Frontend** | React 18, TypeScript, Vite, Redux Toolkit, React Query, Axios, React Router, React Hook Form, Tailwind CSS, Headless UI, Heroicons, Recharts |
| **Database** | MySQL 8+, HikariCP, Flyway, Redis (sessions/cache), Hibernate |
| **DevOps / tools** | Git/GitHub, Docker, GitHub Actions, Prometheus/Grafana, ELK, Sentry, SonarQube, Swagger UI |

---

## Repository structure

| Path | Description |
|------|-------------|
| `backend/` | Spring Boot REST API (Java 17+, Security, JPA, MySQL) |
| `frontend/` | React + TypeScript SPA (Vite, Tailwind, React Query) |
| `database/` | Schema and migrations; start with `schema.sql` |
| `docs/` | PRD and other documentation |

[database/schema.sql](database/schema.sql) implements the **core schema** in [docs/PRD.md](docs/PRD.md) §7.3.3: `users`, `students`, `instructors`, `courses`, `enrollments`, `assignments`, `grades`, `reviews`.

---

## Quick start

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

API at `http://localhost:8080`. **Primary database:** MySQL 8+ ([docs/PRD.md](docs/PRD.md) §7.2.3). Configure JDBC URL, user, and password in `application.properties`; run [database/schema.sql](database/schema.sql) (or use Flyway) to create tables. H2 can be used for local dev if desired.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

App at `http://localhost:3000`; proxy to backend (e.g. in `vite.config.ts`).

### Database

Apply schema to MySQL:

```bash
mysql -u user -p scms_db < database/schema.sql
```

Schema matches [docs/PRD.md](docs/PRD.md) §7.3 (users, students, instructors, courses, enrollments, assignments, grades, reviews).

---

## Documentation

- **[docs/PRD.md](docs/PRD.md)** — **Canonical PRD** for SCMS v2.03. Use this as the requirements reference for all implementation.
- **[docs/PRD-full.md](docs/PRD-full.md)** — Raw export of the original PRD (same content, less structured).

---

## License

Internal/educational use  unless otherwise specified.
