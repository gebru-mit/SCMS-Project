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

### PROMPT 1.3 – SCOPE VALIDATION

Review the PRD and identify:

- Implicit requirements not explicitly stated
- Features that may cause scope creep
- Dependencies between modules

Suggest a safe MVP scope.

---

## SECTION 2: ARCHITECTURE & TECHNICAL DESIGN

### PROMPT 2.1 – SYSTEM ARCHITECTURE
ASK MODE PROMPT
You are a senior software architect designing a production-grade system.

Design a complete, production-ready system architecture for 
the Student & Course Management System (SCMS), strictly aligned with 
the PRD and the following architectural governance rules.
---

## 1. Technology Stack (Fixed)
Frontend:
* React 18
* TypeScript
* Redux Toolkit
* React Query
Backend:
* Spring Boot 3
* Java 17
* Spring Security 6
Database:
* MySQL 8
Caching:
* Redis
Security:
* JWT (access + refresh tokens)
* Role-Based Access Control (RBAC)
Deployment:
* Docker
* GitHub Actions CI/CD

---

## 2. Phased Implementation Roadmap (Mandatory)
The system must be architected to support phased implementation in the
following strict order:
Phase 1 – Foundation Layer
Auth → Users
Phase 2 – Academic Core
Courses → Enrollment
Phase 3 – Academic Workflow
Assignments/Submissions → Grades
Phase 4 – Experience Layer
Reviews
Dashboards
Reports
Notifications

Explain how the architecture enforces this implementation order and 
prevents later phases from altering foundational design decisions.
---

## 3. Critical Dependency Direction (Non-Negotiable)
The system must respect the following dependency path:
Auth → Users → Courses → Enrollment → Assignments → Grades

The Experience modules (Reviews, Dashboards, Reports, Notifications):
* Must consume data from the core
* Must NOT drive schema changes in the core
* Must NOT introduce backward dependencies
* Must NOT mutate core entities directly

Clearly define:
* Allowed dependency directions
* Forbidden dependency directions
* How this is enforced at package/module level
* How this is enforced at database schema level

---

## 4. Four Domain Layers (Explicitly Model Them)
Architect the system around four domain layers:
Foundation Layer
* Auth
* Users
Academic Core
* Courses
* Enrollment
Academic Workflow
* Assignments
* Grades
Experience Layer
* Reviews
* Dashboards
* Reports
* Notifications

For each layer, define:
* Responsibilities
* Owned entities
* Allowed dependencies
* Database ownership boundaries
* API exposure rules

Explain how lower layers never depend on higher layers.

---

## 5. Schema Ownership Boundaries
Define database ownership rules:
* Which modules own which tables
* Which modules may read but not modify certain tables
* How Flyway migrations are governed
* How schema evolution respects the dependency hierarchy

The Experience Layer must be read-only with respect to core domain tables.
Explain how schema drift is prevented across phases.

---

## 6. Prevent Circular Dependencies
Explain:
* How backend packaging prevents circular references
* How feature-based packaging enforces boundaries
* How dependency inversion may be used
* How service-level calls respect directionality

Provide a clear module dependency diagram (text-based).

---

## 7. High-Level Architecture

Provide:
* System component diagram (text format)
* Backend layering (Controller → Service → Domain → Repository)
* Frontend architecture (feature-based modules)
* API boundary definition
* Data flow for:
  * Login
  * Enrollment
  * Assignment submission
  * Grade calculation
  * Dashboard reporting

---

## 8. Scalability & NFR Alignment

Design for:
* 10,000 concurrent users
* ≤ 500ms API response time
* ≥ 99.9% uptime

Explain:
* Stateless backend strategy
* Redis caching usage
* Database indexing strategy
* Pagination requirements
* Read-heavy reporting isolation
* Horizontal scaling approach

---

## 9. Security Architecture Integration
Define:
* JWT flow (access + refresh)
* RBAC enforcement strategy
* Method-level security
* Data access restrictions per role
* How Experience layer access is restricted to read-only operations on core

---

## 10. Output Format Requirements
Your output must include:
1. Executive architectural summary
2. Domain layer breakdown
3. Dependency direction explanation
4. Schema ownership model
5. Backend package structure proposal
6. Frontend folder structure proposal
7. Scalability strategy
8. Security integration overview
9. Text-based dependency diagram
Be opinionated, precise, and enforce architectural discipline.
Assume this system must scale and be maintained for 5+ years.

---
AGENT MODE PROMPT— IMPLEMENT APPROVED SYSTEM ARCHITECTURE (SCMS)

You are now in implementation mode

The SCMS architecture has already been designed and approved in ASK mode.

Your task is NOT to generate backend or frontend project structures.
Your task is NOT to create controllers, services, repositories, migrations, or UI folders.
Those belong to PROMPT 2.2 and PROMPT 2.3.

Your task here is ONLY to formalize and codify the approved architecture into governance documentation and high-level structural boundaries.

Do NOT redesign the architecture.
Do NOT generate implementation scaffolding.

---

OBJECTIVE

Create architecture governance artifacts that define and freeze:

* Domain layer boundaries
* Dependency direction
* Critical path
* Schema ownership rules
* Module responsibility matrix
* Cross-module interaction policy
* Circular dependency prevention rules

---

REQUIRED OUTPUT

1. Create a document at:

/docs/architecture/system-architecture.md

This document must contain:

A. Executive Architecture Summary
B. Four Domain Layers Definition

* Foundation (Auth, Users)
* Academic Core (Courses, Enrollment)
* Academic Workflow (Assignments, Grades)
* Experience (Reviews, Dashboards, Reports, Notifications)

C. Critical Dependency Path Definition
Auth → Users → Courses → Enrollment → Assignments → Grades
Experience consumes core but does not mutate it

D. Architectural Layer Rules

* Allowed dependency directions
* Forbidden dependencies
* Experience read-only policy

E. Schema Ownership Governance

* Which layer owns which tables
* Migration authority boundaries
* Prohibition of cross-layer schema mutation

F. Cross-Module Communication Rules

* Service-to-service interaction policy
* Interface exposure policy
* Event-driven or synchronous interaction notes (if defined)

G. Circular Dependency Prevention Strategy

* Layer isolation principles
* Package visibility guidance
* Architectural enforcement expectations

H. Architectural Constraints for Future Prompts

* PROMPT 2.2 must implement backend structure according to this document
* PROMPT 2.3 must implement frontend structure according to this document
* No deviation without architecture revision

---

OPTIONAL (IF NOT ALREADY PRESENT)

Create a high-level directory placeholder only:

/docs/architecture/
/docs/decisions/

Do NOT create backend source packages.
Do NOT create frontend source folders.
Do NOT generate code files.
Do NOT generate Flyway folders.

---

STRICT RULES

This step defines architectural law.
This step does NOT implement the system.
This step produces governance artifacts only.

The output must be documentation-focused.
No business logic.
No scaffolding.
No source-code tree.

Generate now.

---


### PROMPT 2.2 – BACKEND PROJECT STRUCTURE

You are a senior backend architect.
Design a clean, scalable Spring Boot project structure for SCMS that 
strictly enforces the previously defined system architecture and 
governance rules.

The structure must enforce:
1. Four domain layers:
   * Foundation (Auth, Users)
   * Academic Core (Courses, Enrollment)
   * Academic Workflow (Assignments, Grades)
   * Experience (Reviews, Dashboards, Reports, Notifications)
2. Critical dependency direction:
   Auth → Users → Courses → Enrollment → Assignments → Grades
   Experience modules consume but do NOT mutate core.
3. Prevent circular dependencies at compile-time level.
4. Schema ownership boundaries:
   * Each domain layer owns its entities.
   * Experience layer cannot modify core entities.
   * Core tables cannot be altered by experience modules.

---

## Requirements
1. Propose root package structure (e.g., com.scms)
2. Use feature-based packaging.
3. Inside each module define:

   * controller
   * service
   * repository
   * dto
   * mapper
   * domain
4. Define shared/common modules carefully (no God module).
5. Explain how package structure enforces dependency direction.
6. Show a text-based dependency diagram.
7. Suggest how to enforce boundaries using:

   * Java visibility rules
   * Service interfaces
   * Module separation if needed
8. Explain how Flyway migrations are organized to preserve schema ownership.
Be strict and opinionated.
Assume long-term maintainability and multi-developer team.

### PROMPT 2.3 – FRONTEND PROJECT STRUCTURE

You are a senior frontend architect.
Design a scalable React + TypeScript project structure for SCMS that aligns strictly with the backend architecture and governance model.

The frontend must reflect:
1. Four domain layers:
   * Foundation (Auth, Users)
   * Academic Core (Courses, Enrollment)
   * Academic Workflow (Assignments, Grades)
   * Experience (Reviews, Dashboards, Reports, Notifications)

2. Dependency direction:
   * Experience UI consumes API data from core.
   * Experience UI must not contain business logic that mutates core state directly.
   * Core features must not depend on Experience features.

3. Role-Based Access Control (RBAC) at UI level.

4. Clear separation between:
   * UI components
   * Business logic
   * API layer
   * State management

---

## Requirements
1. Use feature-based folder structure.
2. Organize src/ as:
   * features/
   * shared/
   * api/
   * store/
   * routes/
   * hooks/
   * utils/
3. Each feature module must contain:
   * components
   * pages
   * hooks
   * api
   * types
4. Show how Redux Toolkit and React Query are integrated.
5. Define how role-based rendering is enforced.
6. Prevent cross-feature circular imports.
7. Show how dashboard and reports consume core APIs without duplicating business logic.
8. Explain how large-scale growth (10,000+ users) impacts frontend structure.
Provide a text-based folder tree and dependency explanation.
Be strict and long-term oriented.

---
## SECTION 3: DATABASE & DOMAIN MODELING
Below is your **STRICT, NO-MISTAKE EXECUTION CHECKLIST** 
for running **SECTION 3: DATABASE & DOMAIN MODELING** in Cursor — 
fully aligned with your `all-in-one.txt` master blueprint.
This is written as an **operational runbook**.
Follow it step-by-step. Do not skip steps.
i.e EXECUTION CHECKLIST,operational runbook
# EXECUTION CHECKLIST (Cursor)
Goal:
Generate a production-grade domain model that:

* Matches `schema-full.sql`
* Respects `system-architecture.md`
* Preserves domain layering
* Enforces dependency direction
* Is Flyway-ready
* Is enterprise-safe

---

# 🧭 PHASE 0 — PREPARATION (MANDATORY)

Before touching Cursor:

### ✅ 0.1 Confirm These Files Exist and Are Final

* all-in-one.txt
* schema-full.sql
* system-architecture.md
* modules.md

If any are incomplete → STOP.

---

### ✅ 0.2 Confirm Architectural Direction

Dependency order must be:

→ Foundation
→ Academic Core
→ Academic Workflow
→ Experience

Never reverse.

---

### ✅ 0.3 Confirm Package Strategy

Backend package structure must be:

```
com.scms
 ├── foundation
 ├── core
 ├── workflow
 ├── experience
```

If not structured → fix first.

---

# 🧠 PHASE 1 — DESIGN VALIDATION (ASK MODE ONLY)

⚠️ DO NOT RUN AGENT MODE YET.

---

## 🔹 Step 1.1 – Domain Layer Mapping

Run Ask Mode:

“Analyze schema-full.sql and group entities by architectural layer according to system-architecture.md. Validate dependency direction and detect circular references.”

### ✔ You Must Verify:

* Users, Students, Instructors → Foundation
* Courses, Enrollments → Academic Core
* Assignments, Grades → Workflow
* Reviews, Notifications → Experience

If layering mismatch → STOP and fix schema alignment.

---

## 🔹 Step 1.2 – Relationship & Cardinality Validation

Ask Mode:

“Validate all foreign key relationships and cardinalities from schema-full.sql and identify owning sides.”

### ✔ Confirm:

* OneToMany vs ManyToOne correct
* Self-referencing prerequisites table correct
* Enrollment bridges Student ↔ Course
* Grades reference Submission correctly
* No bidirectional explosion

---

## 🔹 Step 1.3 – Enum Extraction & Mapping

Ask Mode:

“Extract all CHECK constraints and define Java enums.”

### ✔ Confirm:

* Role enum matches DB
* Status enums complete
* No missing constraint mapping
* Enum values stable for migrations

---

## 🔹 Step 1.4 – Aggregate Root Identification

Ask Mode:

“Identify aggregate roots per domain layer.”

### Expected:

Foundation:

* User

Academic Core:

* Course
* Enrollment

Workflow:

* Assignment

Experience:

* Review
* Notification

No aggregate may span multiple layers.

---

## 🔹 Step 1.5 – Flyway Migration Breakdown

Ask Mode:

“Split schema-full.sql into layered Flyway migrations.”

Expected:

* V1__foundation.sql
* V2__academic_core.sql
* V3__workflow.sql
* V4__experience.sql

Verify order correctness.

---

# 🚀 PHASE 2 — CONTROLLED GENERATION (AGENT MODE)

Only begin after Phase 1 is validated.

---

## 🔹 Step 2.1 – Generate BaseEntity First

Agent Mode:

“Generate BaseEntity with:

* id (BIGINT identity)
* created_at
* updated_at
* created_by
* updated_by
* @Version
* Lombok
* JPA annotations
  No business logic.”

✔ Must be abstract
✔ In foundation package

---

## 🔹 Step 2.2 – Generate Foundation Layer Entities

Agent Mode:

“Generate only Foundation entities aligned with schema-full.sql.”

Includes:

* User
* Student
* Instructor
* RefreshToken
* PasswordHistory

### ✔ Validate After Generation:

* Users implements UserDetails
* All relationships LAZY
* Correct mappedBy usage
* No reference to Core layer

If anything references Core → REJECT and regenerate.

---

## 🔹 Step 2.3 – Generate Academic Core Entities

Agent Mode:

Generate only:

* Course
* CoursePrerequisite
* Enrollment

### ✔ Validate:

* References to Foundation allowed
* No reference to Workflow
* Capacity constraints preserved
* Self-reference mapping correct

---

## 🔹 Step 2.4 – Generate Workflow Entities

Agent Mode:

Generate only:

* Assignment
* GradingCategory
* Submission
* Grade

### ✔ Validate:

* Can reference Core
* Can reference Foundation
* Must NOT reference Experience
* Use Set collections
* Proper owning side defined

---

## 🔹 Step 2.5 – Generate Experience Entities

Agent Mode:

Generate only:

* Review
* Notification
* NotificationPreference

### ✔ Critical Validation:

* May reference Foundation
* May reference Course (Core)
* Must NOT reference Workflow
* No cascade to Workflow
* Must behave as read-only domain

---

# 📦 PHASE 3 — REPOSITORY LAYER

Agent Mode:

“Generate repositories per layer.”

Rules:

* One repository per aggregate root
* No cross-layer repository injection
* Extend JpaRepository
* Include pagination-ready methods
* No business logic

After generation, verify package isolation.

---

# 🧱 PHASE 4 — FLYWAY IMPLEMENTATION

Agent Mode (after Ask validation):

Generate:

* V1__foundation.sql
* V2__academic_core.sql
* V3__workflow.sql
* V4__experience.sql

### ✔ Validate:

* Execution order correct
* Foreign keys not referencing future tables
* Drop order reversed
* All indexes included

---

# 🔍 PHASE 5 — STRUCTURAL AUDIT (MANDATORY)

Before moving to Services:

### Run This Ask Mode Audit:

“Validate:

* No circular dependencies
* No bidirectional explosion
* No EAGER fetch usage
* No cross-layer reverse dependency
* Enum alignment complete
* Optimistic locking applied
* Audit fields consistent”

If anything fails → fix before continuing.

---

# 🚫 COMMON FAILURE CHECKLIST

Reject code if:

* Experience references Assignment or Grade
* Enrollment references Assignment
* Users entity contains business logic
* FetchType.EAGER used
* Enums use ORDINAL
* Cascade.ALL used blindly
* Services generated inside entity packages

---

# 🧠 FINAL STRUCTURAL VALIDATION

Your final entity dependency tree must look like:

Foundation
↑
Academic Core
↑
Workflow
↑
Experience

Never downward.

---

# 🎯 SUCCESS CRITERIA

You are ready for SECTION 4 only if:

✔ All entities compile
✔ Flyway runs clean
✔ No circular bean creation
✔ Domain layering preserved
✔ Repositories isolated
✔ Enums synchronized
✔ No architectural violation

---

# 🏁 Strategic Advice

For your SCMS scale and ambition:

Section 3 must be:

Slow
Disciplined
Layered
Validated
Regenerated if necessary

Do not rush this section.
---

## SECTION 4: BACKEND DEVELOPMENT (SPRING BOOT)
Below is your **STRICT, NO-MISTAKE EXECUTION RUNBOOK**
for executing: **SECTION 4 — BACKEND DEVELOPMENT (SPRING BOOT)**
> Phase-by-Phase → ASK → AGENT → Validate → Commit
> Fully aligned with your `all-in-one.txt` master blueprint
> Fully preserving Section 3 guarantees
This is written as an **operational checklist**.
Follow it exactly.

---

# 🚨 GLOBAL RULES (DO NOT SKIP)

Before starting Phase 1:

### ✅ Confirm Section 3 State

* Application starts cleanly
* Flyway migrations V1–V4 applied
* `ddl-auto=validate`
* No EAGER fetch
* No schema mismatch
* All entities compile
* No circular dependencies

If anything fails → STOP.

---

### ✅ Create a New Git Branch

```bash
git checkout -b section-4-backend-development
```

Each phase will be committed separately.

---

# 🔵 EXECUTION STRATEGY

For EACH phase:

```
1️⃣ ASK PROMPT
2️⃣ Review Design Output
3️⃣ AGENT PROMPT
4️⃣ Compile
5️⃣ Run
6️⃣ Smoke Test
7️⃣ Commit
```

Do not skip steps.

---

# 🟢 PHASE 1 — FOUNDATION

Modules:

* Auth
* Users

---

## STEP 1 — ASK MODE (Copy into Cursor)

```
Implement Phase 1 — FOUNDATION layer for SCMS backend.

Modules:
1. Authentication
2. User Management

Architecture Context:
Layered Modular Monolith
Foundation → AcademicCore → Workflow → Experience

STRICT CONSTRAINTS:
- Do NOT modify entities.
- Do NOT modify Flyway migrations.
- Do NOT change fetch types (must remain LAZY).
- Do NOT expose JPA entities in controllers.
- Use DTOs only.
- Controller → Service → Repository.
- Transactions only in service layer.
- Respect ddl-auto=validate.

AUTH REQUIREMENTS:
- Stateless Spring Security 6
- JWT access token
- Refresh token stored in DB
- BCrypt hashing
- Register, Login, Refresh, Logout endpoints
- Role-based access control
- @PreAuthorize usage
- Global exception handling

USER REQUIREMENTS:
- View own profile
- Update own profile
- Admin-only role assignment
- Soft disable if supported
```

---

## EXPECTED OUTPUT (ASK MODE)

You should receive:

* File structure plan
* Controller class list
* Service class list
* DTO list
* Security configuration plan
* Exception handling strategy
* No entity modification suggestion

If it suggests:

* Changing entity fields ❌
* Adding new DB columns ❌
* Changing fetch types ❌

→ STOP.

---

## STEP 2 — AGENT MODE (Copy into Cursor)

```
Generate Phase 1 — FOUNDATION layer implementation based on approved design.

Generate:
- AuthController
- UserController
- AuthService
- UserService
- JWT utilities
- Security configuration
- DTOs
- Exception handler

Follow all constraints previously defined.
Do NOT modify entities or migrations.
```

---

## EXPECTED OUTPUT (AGENT MODE)

You must see:

✔ Controllers created
✔ Services created
✔ DTOs created
✔ Security config class
✔ No entity file changes
✔ No migration file changes

---

## VALIDATION CHECK

Run:

```bash
mvn clean install
```

Then:

```bash
mvn spring-boot:run
```

Expected:

✔ Application starts
✔ Flyway validates
✔ No schema mismatch
✔ No bean errors
✔ Security config loads

Test:

* Register
* Login
* Access secured endpoint

If success → Commit:

```bash
git add .
git commit -m "Phase 1 - Foundation implemented"
```

---

# 🟡 PHASE 2 — ACADEMIC CORE

Modules:

* Courses
* Enrollment

---

## STEP 1 — ASK MODE

```
Implement Phase 2 — ACADEMIC CORE layer.

Modules:
- Course Management
- Enrollment Management

Constraints:
- Do NOT modify entities.
- Maintain LAZY fetch.
- Use DTOs only.
- Transactions in service layer only.
- No cross-layer reverse imports.

COURSE:
- Create course (Instructor only)
- Update own course
- Publish/unpublish
- Pagination/filtering
- Prevent delete if enrolled students exist

ENROLLMENT:
- Student enroll
- Student withdraw
- Prevent duplicate enrollment
- Validate prerequisites
- Enforce capacity
- Concurrency-safe logic
```

---

## EXPECTED OUTPUT (ASK MODE)

You should receive:

* Service logic plan
* Validation rules
* Transaction boundaries
* DTO definitions
* Pagination strategy
* No schema changes proposed

---

## STEP 2 — AGENT MODE

```
Generate Phase 2 — Academic Core implementation.

Generate:
- CourseController
- CourseService
- EnrollmentController
- EnrollmentService
- DTOs
- Validation logic
- Secure endpoints

Follow all constraints.
Do NOT modify entities or migrations.
```

---

## VALIDATION CHECK

Compile + Run

Test:

* Instructor creates course
* Student enrolls
* Duplicate enrollment blocked
* Capacity enforced
* Pagination works

If stable → Commit:

```bash
git commit -m "Phase 2 - Academic Core implemented"
```

---

# 🟠 PHASE 3 — WORKFLOW

Modules:

* Assignments
* Grades

---

## STEP 1 — ASK MODE

```
Implement Phase 3 — WORKFLOW layer.

Modules:
- Assignments
- Grades

Constraints:
- Do NOT modify schema.
- Preserve optimistic locking.
- Use DTO mapping only.
- Transactions in service layer.
- Respect layer boundaries.

ASSIGNMENT:
- Instructor creates assignment
- Deadline enforcement
- Student submission (enrolled only)
- Prevent late submission

GRADES:
- Instructor assigns grade
- Weighted calculation
- Grade history
- Final approval locks editing
```

---

## EXPECTED OUTPUT

* Business rule breakdown
* Transaction plan
* Grade calculation logic
* Optimistic locking usage
* No entity edits

---

## STEP 2 — AGENT MODE

```
Generate Phase 3 — Workflow implementation.

Generate:
- AssignmentController
- AssignmentService
- GradeController
- GradeService
- DTOs
- Validation
- Secure endpoints

Follow strict constraints.
```

---

## VALIDATION

Test:

* Create assignment
* Submit before deadline
* Reject after deadline
* Assign grade
* Lock grade after approval

If stable → Commit:

```bash
git commit -m "Phase 3 - Workflow implemented"
```

---

# 🔵 PHASE 4 — EXPERIENCE

Modules:

* Reviews
* Dashboards
* Reports
* Notifications

This must be READ-HEAVY and NON-INTRUSIVE.

---

## STEP 1 — ASK MODE

```
Implement Phase 4 — EXPERIENCE layer.

Modules:
- Reviews
- Dashboards
- Reports
- Notifications

Constraints:
- Do NOT modify lower-layer schema.
- Experience must not mutate core entities.
- Read-heavy services.
- Use projections where needed.
- DTO-based API responses only.

Define read models and service plans.
```

---

## EXPECTED OUTPUT

* Read-only service strategy
* Projection usage plan
* Dashboard aggregation logic
* Report DTO design
* Notification trigger strategy
* No cross-layer violation

---

## STEP 2 — AGENT MODE

```
Generate Phase 4 — Experience implementation.

Generate:
- ReviewController
- DashboardController
- ReportController
- NotificationController
- Read-only services
- DTO projections

Respect strict constraints.
Do NOT alter lower layers.
```

---

## VALIDATION

Test:

* Submit review
* View dashboard
* Generate report
* Notification trigger works

Ensure:

✔ No Workflow entity mutation
✔ No new schema created
✔ No fetch type changed

Commit:

```bash
git commit -m "Phase 4 - Experience implemented"
```

---

# 🧠 FINAL SYSTEM VALIDATION

After Phase 4:

Run full system test:

```bash
mvn clean install
mvn spring-boot:run
```

Verify:

✔ All endpoints secured
✔ No circular dependencies
✔ No LazyInitializationException
✔ No EAGER fetch introduced
✔ No entity modifications
✔ Flyway validate passes

---

# 🏁 END STATE

You will have:

✔ All 10 modules implemented
✔ 4 Phases completed
✔ Section 3 guarantees preserved
✔ Layered modular monolith intact
✔ Deterministic schema
✔ Production-ready backend

---

When you are ready,
next we can:

* Perform a **Post-Section 4 Architectural Audit**
* Or design Section 5 (Frontend / Integration) with same discipline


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
