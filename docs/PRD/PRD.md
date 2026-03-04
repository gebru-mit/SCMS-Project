# Product Requirements Document (PRD)
# Student and Course Management System (SCMS)

**Version:** 2.03  
**Date:** December 17, 2026  
**Status:** For Development

---

## Contents

| Section | Title |
|---------|-------|
| 1 | Executive Summary |
| 1.1 | Product Vision |
| 1.2 | Problem Statement |
| 1.3 | Solution Overview & Value Proposition |
| 2 | Product Overview |
| 2.1 | Product Description |
| 2.2 | Goals & Business Objectives |
| 2.2.1 | Primary Goals |
| 2.2.2 | Business Objectives |
| 2.3 | Success Criteria & Key Outcomes |
| 3 | Scope Definition |
| 3.1 | In-Scope Features & Functionalities |
| 4 | Stakeholders & Target User Personas |
| 4.1 | Administrator |
| 4.2 | Instructor |
| 4.3 | Student |
| 5 | Functional Requirements (By Module) |
| 5.1 | Authentication & Authorization Module |
| 5.1.1 | User Registration & Login |
| 5.1.2 | Role-Based Access Control (RBAC) Matrix |
| 5.2 | Core User Management Module |
| 5.2.1 | User Profile Management (CRUD) |
| 5.2.2 | Role Assignment & Permissions |
| 5.3 | Course Management Module |
| 5.3.1 | Course Lifecycle (Create, Read, Update, Delete) |
| 5.3.2 | Course Catalog, Search, and Filtering |
| 5.3.3 | Syllabus & Content Management |
| 5.4 | Enrollment Management Module |
| 5.4.1 | Enrollment/Withdrawal Workflow |
| 6.4.2 | Prerequisite Validation & Waitlist Management |
| 5.4.3 | Capacity Tracking |
| 5.5 | Assignment & Grade Management Module |
| 5.6 | Review & Feedback System Module |
| 5.7 | Dashboard, Reporting & Analytics Module |
| 6 | Non-Functional Requirements (NFRs) |
| 7 | Technical Specifications |
| 7.1 | System Architecture Overview |
| 7.2 | Technology Stack |
| 7.3 | Database Schema (Data Model) |
| 7.3.1 | The Entity-Relationships(ER) diagram |
| 7.3.2 | Core Tables |
| 7.3.3 | Complete SQL Schema |

---

## 1. Executive Summary

### 1.1 Product Vision

To create a comprehensive, secure, and efficient platform for educational institutions to manage students, instructors, courses, and academic operations with role-based access and real-time data management, ultimately becoming a reliable and extensible academic management solution that supports current operational needs while enabling future feature expansion and scalability.

### 1.2 Problem Statement

Educational institutions currently face significant challenges including:

- Disjointed Information Systems: Fragmented student and course data across multiple platforms
- Manual Processes: Time-consuming enrollment and grading workflows requiring manual intervention
- Communication Gaps: Inefficient communication between administrators, instructors, and students
- Security Concerns: Inadequate protection of sensitive academic data
- Lack of Centralization: Absence of unified review and feedback mechanisms
- Reporting Limitations: Difficulty generating consolidated reports for data driven decision making

### 1.3 Solution Overview & Value Proposition

The SCMS is a full-stack web application that provides:

- Centralized Management: Unified platform for all academic entities (students, instructors, courses)
- Automated Workflows: Streamlined enrollment, grading, and feedback processes
- Secure Access Control: Robust role-based permissions ensuring data security
- Realtime Synchronization: Live updates across all system components
- Comprehensive Analytics: Advanced reporting tools for all stakeholders
- Enhanced Collaboration: Built-in communication and feedback channels

Primary Value:

- For Institutions: 40% reduction in administrative workload, 99.9% data accuracy
- For Instructors: 50% faster grading process, improved student engagement tracking
- For Students: Simplified enrollment, transparent grading, timely feedback

---

## 2. Product Overview

### 2.1 Product Description

SCMS is a centralized academic administration platform that enables educational institutions to manage users, courses, enrollments, academic performance, and feedback through a single, integrated system. The platform supports three primary user roles (Administrator, Instructor, Student) with role-specific functionality, dashboards, and workflows designed to optimize academic operations and enhance the educational experience.

### 2.2 Goals & Business Objectives

#### 2.2.1 Primary Goals

- Centralize all student, course, instructor, and enrollment data
- Reduce manual administrative workload by 60%
- Enable secure, role-based access to academic information
- Improve transparency and communication among all users
- Ensure data consistency, integrity, and security

#### 2.2.2 Business Objectives

- Increase operational efficiency within educational institutions
- Support scalability for growing user bases and data volumes
- Provide actionable insights through comprehensive analytics
- Reduce errors in academic recordkeeping
- Enhance user satisfaction across all roles

### 2.3 Success Criteria & Key Outcomes

| Metric | Target | Measurement Method |
|--------|--------|---------------------|
| System Uptime | ≥ 99.9% | Monitoring dashboards |
| User Registration Completion Rate | ≥ 90% | Analytics tracking |
| Course Enrollment Success Rate | ≥ 95% | System logs |
| Average Grade Submission Time | ≤ 48 hours | Time tracking |
| User Satisfaction Score | ≥ 4/5 | Quarterly surveys |
| Page Load Time | ≤ 3 seconds | Performance monitoring |
| API Response Time (95th percentile) | ≤ 500ms | API monitoring |
| Concurrent User Support | 10,000 users | Load testing results |
| Data Accuracy Rate | 99.9% | Audit reports |
| Reduction in Manual Processes | 60% | Time-motion studies |

---

## 3. Scope Definition

### 3.1 In-Scope Features & Functionalities

**Core System:**

- User authentication and authorization (email/password, JWT)
- Role-based access control (Admin, Instructor, Student)
- User profile management with role-specific views

**Academic Management:**

- Course creation, management, and categorization
- Student registration, onboarding, and record management
- Instructor assignment and workload management
- Enrollment system with waitlist and prerequisite validation

**Academic Operations:**

- Assignment creation, submission, and tracking
- Grade management with weighted calculations
- Course reviews and rating system (5 stars)

**Reporting & Analytics:**

- Role-specific dashboards
- Administrative reports (enrollment stats, course popularity, instructor performance)
- Student success analytics and progress tracking

**Technical Infrastructure:**

- RESTful API with comprehensive endpoints
- Responsive web-based user interface
- MySQL database with optimized schema
- Spring Boot backend with React frontend

---

## 4. Stakeholders & Target User Personas

### 4.1 Administrator

**Demographics:**

- Age: 25
- Technical Proficiency: Intermediate to Advanced
- Primary Device: Desktop computer
- Frequency of Use: Daily

**Goals:**

- Ensure system stability and security
- Manage user accounts and permissions
- Generate institutional reports
- Monitor system usage and performance
- Maintain data integrity and compliance

**Needs:**

- Full system control and configuration options
- Comprehensive audit trails and activity logs
- Bulk user management capabilities
- Customizable reporting tools
- System health monitoring dashboards

**Pain Points:**

- Manual user account creation and management
- Lack of consolidated reports requiring data compilation from multiple sources
- Difficulty tracking system usage patterns
- Time-consuming data export processes
- Limited oversight of instructor-student interactions

**Key Tasks:**

- Create and deactivate user accounts
- Assign and modify user roles
- Generate enrollment and performance reports
- Monitor and moderate course reviews
- Configure system settings and parameters

### 4.2 Instructor

**Demographics:**

- Age: 25
- Technical Proficiency: Basic to Intermediate
- Primary Device: Laptop/Desktop, occasional tablet
- Frequency of Use: Daily during academic terms

**Goals:**

- Deliver course content effectively
- Assess student performance accurately
- Provide timely feedback
- Manage classroom dynamics
- Track student progress

**Needs:**

- Intuitive grade management interface
- Efficient assignment creation tools
- Student performance analytics
- Communication channels with students
- Course material organization

**Pain Points:**

- Manual grade calculation and entry
- Disorganized student submission management
- Difficulty tracking individual student progress
- Time-consuming feedback provision
- Limited visibility into student engagement

**Key Tasks:**

- Create and manage course assignments
- Enter and calculate student grades
- Provide assignment feedback
- Monitor student enrollment and attendance
- Respond to student inquiries and course reviews

### 4.3 Student

**Demographics:**

- Age: 18
- Technical Proficiency: Intermediate to Advanced
- Primary Device: Smartphone (40%), Laptop (60%)
- Frequency of Use: Multiple times daily during academic terms

**Goals:**

- Successfully complete academic requirements
- Track academic progress
- Access course materials efficiently
- Receive timely feedback
- Plan academic schedule

**Needs:**

- Simple course enrollment process
- Transparent grade viewing and calculation
- Easy assignment submission
- Access to course resources
- Communication with instructors

**Pain Points:**

- Complex and confusing enrollment procedures
- Delayed grade updates and feedback
- Difficulty tracking assignment deadlines
- Limited visibility into course requirements
- Poor organization of academic materials

**Key Tasks:**

- Browse and search for available courses
- Enroll in and withdraw from courses
- Submit assignments before deadlines
- View grades and academic progress
- Submit course reviews and feedback

---

## 5. Functional Requirements (By Module)

### 5.1 Authentication & Authorization Module

#### 5.1.1 User Registration & Login

- FRAUTH001: Users shall be able to register using email and password
- FRAUTH002: Email verification shall be required for account activation
- FRAUTH003: Users shall be able to log in with email and password
- FRAUTH004: Login shall support "Remember Me" functionality with 30-day cookie
- FRAUTH005: System shall display appropriate error messages for invalid credentials

#### 5.1.2 Role-Based Access Control (RBAC) Matrix

| Permission | Admin | Instructor | Student |
|------------|-------|------------|---------|
| **User Management** | | | |
| Create Users | ✓ | ✗ | ✗ |
| View All Users | ✓ | Limited* | Limited* |
| Edit Any User | ✓ | ✗ | ✗ |
| Deactivate Users | ✓ | ✗ | ✗ |
| **Course Management** | | | |
| Create Courses | ✓ | ✓** | ✗ |
| Edit Any Course | ✓ | ✓** | ✗ |
| Delete Courses | ✓ | ✓** | ✗ |
| View All Courses | ✓ | ✓ | ✓ |
| **Enrollment Management** | | | |
| Enroll Students | ✓ | ✗ | ✓*** |
| View All Enrollments | ✓ | Limited† | Limited† |
| Modify Enrollments | ✓ | ✗ | ✓*** |
| **Grade Management** | | | |
| Enter Grades | ✓ | ✓‡ | ✗ |
| View All Grades | ✓ | Limited‡ | Limited‡ |
| Modify Grades | ✓ | ✓‡ | ✗ |
| **Review Management** | | | |
| Create Reviews | ✗ | Limited§ | ✓¶ |
| View All Reviews | ✓ | ✓ | ✓ |
| Moderate/Delete Reviews | ✓ | Limited§ | ✗ |

*Limited = Can only view own profile or assigned students/instructors  
**Only for courses they instruct  
***Only for own enrollment  
†Only for courses they instruct or enrolled in  
‡Only for courses they instruct or enrolled in  
§Can respond to reviews for their courses  
¶Only for courses they've completed

#### 5.1.3 Session & Password Management

- FRAUTH006: Sessions shall automatically expire after 24 hours of inactivity
- FRAUTH007: Users shall be able to reset password via email link
- FRAUTH008: Password complexity requirements: minimum 8 characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
- FRAUTH009: System shall prevent password reuse from last 5 passwords
- FRAUTH010: Failed login attempts shall be limited to 10 before temporary lockout (15 minutes)

### 5.2 Core User Management Module

#### 5.2.1 User Profile Management (CRUD)

- FRUSER001: Users shall be able to view and edit their own profile information
- FRUSER002: Profile shall include: first name, last name, email, phone, address, profile picture, bio
- FRUSER003: Role-specific profile fields:
  - Students: Major, GPA, Enrollment Date, Expected Graduation
  - Instructors: Department, Office Location, Hire Date, Office Hours
  - Admins: Department, Position, Start Date
- FRUSER004: Users shall be able to upload profile picture (max 5MB, JPG/PNG)
- FRUSER005: Profile changes shall be logged for audit purposes

#### 5.2.2 Role Assignment & Permissions

- FRUSER006: Admins shall be able to assign roles during user creation
- FRUSER007: Admins shall be able to modify user roles
- FRUSER008: System shall prevent removal of last admin account
- FRUSER009: Role changes shall trigger permission reevaluation immediately
- FRUSER010: Users shall see only role-appropriate interface elements

### 5.3 Course Management Module

#### 5.3.1 Course Lifecycle (Create, Read, Update, Delete)

- FRCOURSE001: Instructors and Admins shall be able to create new courses
- FRCOURSE002: Required course fields: Course Code (unique), Title, Description, Credits, Department, Level, Max Capacity
- FRCOURSE003: Optional fields: Prerequisites, Schedule, Room, Syllabus, Learning Objectives
- FRCOURSE004: Course statuses: Draft, Published, Archived, Cancelled
- FRCOURSE005: Only Admins shall be able to permanently delete courses
- FRCOURSE006: Course updates shall notify enrolled students if Published

#### 5.3.2 Course Catalog, Search, and Filtering

- FRCOURSE007: All users shall be able to browse course catalog
- FRCOURSE008: Search functionality shall support: keyword, department, instructor, course code
- FRCOURSE009: Filters shall include: Department, Level, Credits, Instructor, Schedule, Availability
- FRCOURSE010: Search results shall be paginated (10/25/50 items per page)
- FRCOURSE011: Courses shall be sortable by: Title, Course Code, Instructor, Enrollment Count

#### 5.3.3 Syllabus & Content Management

- FRCOURSE012: Instructors shall be able to upload syllabus document (PDF/DOCX)
- FRCOURSE013: Course materials section shall support: Documents, Links, Videos, Images
- FRCOURSE014: Materials shall be organized into folders/categories
- FRCOURSE015: Announcement system for course-specific updates
- FRCOURSE016: Content access shall be restricted to enrolled students and instructors

### 5.4 Enrollment Management Module

#### 5.4.1 Enrollment/Withdrawal Workflow

- FRENROLL001: Students shall be able to enroll in published courses
- FRENROLL002: Enrollment shall validate: prerequisites, capacity, time conflicts
- FRENROLL003: Enrollment statuses: Pending, Enrolled, Waitlisted, Withdrawn, Completed
- FRENROLL004: Students shall be able to withdraw from courses before deadline
- FRENROLL005: Withdrawal after deadline shall require Admin approval
- FRENROLL006: Automatic enrollment from waitlist when spots become available

#### 6.4.2 Prerequisite Validation & Waitlist Management

- FRENROLL007: System shall check prerequisite courses completed with minimum grade
- FRENROLL008: Prerequisite overrides shall require Instructor/Admin approval
- FRENROLL009: Waitlist shall maintain position order (first-come, first-served)
- FRENROLL010: Waitlisted students shall be notified when spots become available
- FRENROLL011: Waitlist offer shall expire after 24 hours without response

#### 5.4.3 Capacity Tracking

- FRENROLL012: Realtime enrollment count display on course listings
- FRENROLL013: Automatic closure of enrollment when capacity reached
- FRENROLL014: Capacity override capability for Admins/Instructors
- FRENROLL015: Enrollment reports showing capacity utilization

### 5.5 Assignment & Grade Management Module

#### 5.5.1 Assignment Creation, Submission, and Tracking

- FRASSIGN001: Instructors shall be able to create assignments with: Title, Description, Due Date, Max Points, Submission Type
- FRASSIGN002: Submission types: Text entry, File upload, URL, No submission
- FRASSIGN003: File upload restrictions: Max 100MB, allowed types: PDF, DOC, DOCX, PPT, ZIP
- FRASSIGN004: Students shall be able to submit assignments before due date
- FRASSIGN005: Late submissions shall be flagged and optionally penalized
- FRASSIGN006: Submission history shall be maintained for audit purposes

#### 5.5.2 Grade Entry, Weighted Calculations, and Analytics

- FRGRADE001: Instructors shall be able to enter grades for assignments
- FRGRADE002: Grade entry shall support: points, percentage, letter grade
- FRGRADE003: Weighted grading categories (e.g., Exams 40%, Homework 30%, Projects 30%)
- FRGRADE004: Automatic final grade calculation based on weights
- FRGRADE005: Grade distribution analytics for instructors
- FRGRADE006: Grade change history tracking
- FRGRADE007: Final grade submission workflow with Admin approval

#### 5.5.3 Feedback & Rubric-Based Grading

- FRFEEDBACK001: Instructors shall be able to provide text feedback on assignments
- FRFEEDBACK002: Rubric-based grading with customizable criteria
- FRFEEDBACK003: Peer review system for selected assignments
- FRFEEDBACK004: Anonymous feedback option for peer reviews
- FRFEEDBACK005: Feedback analytics showing common student challenges

### 5.6 Review & Feedback System Module

#### 5.6.1 Course Rating & Reviews

- FRREVIEW001: Students shall be able to submit reviews for completed courses
- FRREVIEW002: Review shall include: Rating (15 stars), Comment, Date
- FRREVIEW003: Reviews shall be editable for 7 days after submission
- FRREVIEW004: Average rating calculation and display on course pages

### 5.7 Dashboard, Reporting & Analytics Module

#### 5.7.1 Role-Specific Personal Dashboards

**Admin Dashboard:**

- System health metrics
- Recent user activity
- Enrollment statistics
- Pending approvals
- System notifications

**Instructor Dashboard:**

- Assigned courses
- Upcoming assignments to grade
- Student performance overview
- Course review summaries
- Office hour schedule

**Student Dashboard:**

- Current course enrollment
- Upcoming assignment deadlines
- Recent grades
- Academic progress tracking
- Course recommendations

#### 5.7.2 Administrative Reports

- Enrollment Reports: By department, course, instructor, demographic
- Performance Reports: Grade distributions, success rates, trends
- Instructor Reports: Workload, student evaluations, course ratings
- System Usage Reports: Active users, peak times, feature usage
- Compliance Reports: FERPA, accessibility, data retention

#### 5.7.3 Notification Center

- Notification Types: Assignment deadlines, grade postings, enrollment confirmations, system announcements
- Delivery Channels: In-app notifications, email digests
- Preferences: User-configurable notification settings
- Read Status: Tracking of notification views
- Archiving: Automatic archiving after 90 days

---

## 6. Non-Functional Requirements (NFRs)

### 6.1 Performance Requirements

#### 6.1.1 Page Load & API Response Time Standards

| Metric | Target | Measurement Condition |
|--------|--------|------------------------|
| Initial Page Load | ≤ 3 seconds | First content-ful paint, 100MBps connection |
| API Response Time (95th percentile) | ≤ 500ms | Database under normal load |
| Search Queries | ≤ 2 seconds | 10,000+ course catalog |
| Report Generation | ≤ 10 seconds | Complex multijoin queries |
| Dashboard Load | ≤ 2 seconds | With cached data |
| File Upload | ≤ 30 seconds | 100MB file, standard connection |

#### 6.1.2 Concurrent User Support & Scalability Targets

- Baseline: Support 1,000 concurrent users
- Target: Support 10,000 concurrent users
- Peak Capacity: Handle 20,000 concurrent users with degraded performance
- Data Volume: Support 100,000+ student records
- Growth Projection: 20% year-over-year user increase

**Scalability Strategy:**

- Horizontal Scaling: Stateless application servers behind load balancer
- Database Scaling: Read replicas for reporting, connection pooling
- Caching: Redis cache for frequently accessed data
- CDN: Static assets delivered via content delivery network
- Pagination: All list views support pagination

### 6.2 Security Requirements

#### 6.2.1 Authentication

- Encryption: Password hashing using bcrypt with work factor 12
- JWT Configuration: 256bit HS256 algorithm, 15minute access token, 7day refresh token
- Session Management: Secure, HTTP only cookies for web clients
- Multifactor Authentication: Optional 2FA using TOTP (Time-based One Time Password)

#### 6.2.2 Data Protection

- At Rest: Database encryption using AES256
- In Transit: TLS 1.3 for all communications
- Input Validation: Server-side validation for all inputs
- Output Encoding: Context aware output encoding to prevent XSS

#### 6.2.3 Threat Protection

- SQL Injection: Prepared statements, parameterized queries, ORM usage
- XSS: Content Security Policy (CSP), input sanitization
- CSRF: Synchronizer token pattern for state-changing operations
- DDoS: Rate limiting, IP filtering at application layer
- Data Leakage: Principle of least privilege, data masking

#### 6.2.4 Compliance Requirements

- FERPA: Family Educational Rights and Privacy Act compliance
- GDPR: General Data Protection Regulation (for international students)
- Accessibility: WCAG 2.1 AA compliance
- Audit: Comprehensive logging of all data access and modifications

### 6.3 Usability & Design Requirements

#### 6.3.1 UI/UX Guidelines

**Design Philosophy:**

- Clean, academic, and professional aesthetic
- Intuitive navigation with minimal learning curve
- Consistent interaction patterns across all modules
- Accessibility as a core design principle

**Color Scheme:**

- Primary: Blue (#2563eb) Trust, knowledge, stability
- Secondary: Green (#10b981) Growth, success, achievement
- Accent: Amber (#f59e0b) Attention, warning, action
- Neutral Background: Gray (#f3f4f6) Clean, non-distracting
- Text: Gray (#1f2937) High contrast for readability

**Typography:**

- Headings: Inter font family, weights 600700
- Body Text: System font stack (Segoe UI, Roboto, system-ui)
- Code/Monospace: 'SF Mono', Monaco, 'Courier New'
- Scale: Modular scale with base 16px, ratio 1.25

#### 6.3.2 Responsive Design & Breakpoints

| Breakpoint | Prefix | Typical Devices |
|------------|--------|-----------------|
| < 640px | xs | Mobile phones |
| ≥ 640px | sm | Large phones |
| ≥ 768px | md | Tablets |
| ≥ 1024px | lg | Laptops |
| ≥ 1280px | xl | Desktops |
| ≥ 1536px | 2xl | Large screens |

**MobileFirst Implementation:**

- Touch-friendly interface elements (min 44px touch targets)
- Simplified navigation for mobile
- Progressive enhancement based on screen size
- Conditional loading of heavy components

#### 6.3.3 Component Library Specifications

**Core Components:**

- Forms: Consistent validation, error states, help text
- Data Tables: Sorting, filtering, pagination, row selection
- Modals: Focus trapping, escape close, backdrop click
- Notifications: Toast system with auto-dismiss, manual close
- Loading States: Skeleton screens, spinners, progress indicators
- Cards: Consistent padding, shadows, hover states
- Navigation: Breadcrumbs, sidebars, top bars, tabs

**Interaction Guidelines:**

- Feedback: Immediate visual feedback for all actions
- Transitions: Smooth CSS transitions (300ms standard)
- Error Handling: Clear, actionable error messages
- Confirmation: Destructive actions require confirmation
- Undo: Where possible, provide undo functionality

### 6.4 Reliability & Maintainability

#### 6.4.1 System Uptime SLA

- Target: 99.9% uptime (≤ 8.76 hours downtime per year)
- Maintenance Windows: Scheduled during low-usage periods (Weekends, 25 AM)
- Monitoring: 24/7 monitoring with alerting for critical issues
- Backup: Daily automated backups with 30day retention
- Disaster Recovery: RTO (Recovery Time Objective) ≤ 4 hours, RPO (Recovery Point Objective) ≤ 1 hour

#### 6.4.2 Error Handling, Logging, and Monitoring

**Error Handling:**

- Graceful degradation when services are unavailable
- User-friendly error pages with troubleshooting guidance
- Retry logic for transient failures

**Logging Strategy:**

- Application Logs: Structured JSON logging with correlation IDs
- Audit Logs: All data modifications with user and timestamp
- Access Logs: All API requests with response codes and timing
- Error Logs: Stack traces, context, and severity levels
- Retention: 90 days hot storage, 1-year cold storage

**Monitoring & Alerting:**

- Infrastructure: CPU, memory, disk, network metrics
- Application: Request rates, error rates, response times
- Business: User registrations, enrollments, assignments submitted
- Alerting: PagerDuty/Slack integration for critical issues

---

## 7. Technical Specifications

### 7.1 System Architecture Overview

**Key Architecture Decisions:**

- Layered Architecture: Presentation → Application → Domain → Infrastructure
- Microservices Ready: Modular design allowing future service extraction
- API First: All functionality exposed via REST API
- Stateless: Session data stored in Redis, not application servers
- CQRS Pattern: Separate models for commands and queries where beneficial

### 7.2 Technology Stack

#### 7.2.1 Frontend

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Framework | React | 18.2+ | UI component library |
| Language | TypeScript | 5.0+ | Type-safe JavaScript |
| State Management | Redux Toolkit | 1.9+ | Global state management |
| API Communication | Axios | 1.4+ | HTTP client |
| Routing | React Router | 6.14+ | Client-side routing |
| Forms | React Hook Form | 7.45+ | Form handling and validation |
| Server State | React Query | 4.29+ | API data caching and synchronization |
| Styling | Tailwind CSS | 3.3+ | Utility-first CSS framework |
| UI Components | Headless UI | 1.7+ | Un-styled accessible components |
| Icons | Heroicons | 2.0+ | Icon library |
| Charts | Recharts | 2.5+ | Data visualization |
| Date Handling | date-fns | 2.30+ | Date manipulation |
| Build Tool | Vite | 4.4+ | Fast development and build |

#### 7.2.2 Backend

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Framework | Spring Boot | 3.1+ | Application framework |
| Language | Java | 17+ | Backend programming language |
| Security | Spring Security | 6.1+ | Authentication and authorization |
| JWT | jwt | 0.11.5 | JSON Web Token implementation |
| Persistence | Spring Data JPA | 3.1+ | Database abstraction |
| Database | MySQL Driver | 8.0+ | Database connectivity |
| Validation | Jakarta Validation | 3.0+ | Input validation |
| Documentation | Spring Doc Open API | 2.2+ | API documentation |
| Testing | JUnit 5, Mockito | 5.9+ | Unit and integration testing |
| Build Tool | Maven | 3.9+ | Dependency management and build |
| Logging | Logback | 1.4+ | Application logging |

#### 7.2.3 Database

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Database | MySQL | 8.0+ | Primary relational database |
| Connection Pool | HikariCP | 5.0+ | Database connection pooling |
| Migration | Flyway | 9.0+ | Database migration management |
| Caching | Redis | 7.0+ | Session and data caching |
| ORM | Hibernate | 6.2+ | Object-relational mapping |

#### 7.2.4 DevOps & Tools

| Category | Tools | Purpose |
|-----------|-------|---------|
| Version Control | Git, GitHub | Source code management |
| Containerization | Docker, Docker Compose | Environment consistency |
| CI/CD | GitHub Actions | Automated testing and deployment |
| API Testing | Postman, Insomnia | API development and testing |
| Monitoring | Prometheus, Grafana | System monitoring |
| Logging | ELK Stack (Elastic, Logstash, Kibana) | Log aggregation and analysis |
| Error Tracking | Sentry | Application error monitoring |
| Code Quality | SonarQube | Static code analysis |
| Documentation | Swagger UI | Interactive API documentation |

### 7.3 Database Schema (Data Model)

#### 7.3.1 The Entity-Relationships(ER) diagram

The SCMS database is a relational model designed around academic entities and workflows.

At its core, it uses:

- A base users table with role-based specialization
- Clear many-to-many relationships (students ↔ courses)
- Supporting entities for assignments, grades, reviews, and analytics
- Strong referential integrity and auditability

The design follows:

- Normalized schema (3NF)
- Clear ownership of data
- Scalability for large institutions

```
users (Base)
├── students (extends users)
├── instructors (extends users)
│
courses
├── assignments
│   └── grades
│
enrollments (junction: students ↔ courses)
└── grades
    └── assignment (via assignment_id)
│
reviews (students → courses)
```

| Relationship | Type | Explanation |
|--------------|------|--------------|
| Users → Students | One-to-One | A student is a specialized user |
| Users → Instructors | One-to-One | An instructor is a specialized user |
| Instructor → Courses | One-to-Many | One instructor teaches many courses |
| Students ↔ Courses | Many-to-Many | Managed through enrollments |
| Course → Assignments | One-to-Many | Each course has multiple assignments |
| Assignment → Grades | One-to-Many | Grades per assignment per student |
| Student → Reviews | One-to-Many | Students review multiple courses |
| Course → Reviews | One-to-Many | Courses receive many reviews |

#### 7.3.2 Core Tables

**7.3.2.1. USERS (Base Entity)**

**Purpose:** Stores all system users, regardless of role.

**Why it exists:** Avoids duplication and centralizes authentication, authorization, and identity.

**Key characteristics:**

- Single source of truth for login and identity
- Role determines permissions and UI behavior
- Parent table for Students and Instructors

**Important columns:**

- id (PK): Unique user identifier
- email (unique): Login credential
- password_hash: Encrypted password
- role: ADMIN, INSTRUCTOR, STUDENT
- is_active: Soft-delete / suspension support
- created_at, updated_at, last_login_at: Audit & security tracking

---

**7.3.2.2 STUDENTS (Role-Specific Extension)**

**Purpose:** Stores student-specific academic information.

**Relationship:** One-to-One with users; students.student_id is also a foreign key to users.id

**Why separate table:** Keeps academic data isolated from generic user identity.

**Key columns:**

- student_id (PK, FK → users.id)
- student_number (unique institutional ID)
- enrollment_date
- expected_graduation
- major, minor
- gpa, total_credits_earned

---

**7.3.2.3 INSTRUCTORS (Role-Specific Extension)**

**Purpose:** Stores instructor-specific professional information.

**Relationship:** One-to-One with users

**Key columns:**

- instructor_id (PK, FK → users.id)
- department
- office_location
- hire_date
- office_hours

---

**7.3.2.4 COURSES**

**Purpose:** Represents academic courses offered by the institution.

**Relationship:** One Instructor → Many Courses; One Course → Many Students (via enrollments)

**Key columns:**

- id (PK)
- course_code (unique)
- title, description
- credits, level, department
- max_capacity
- status (Draft, Published, Archived, Cancelled)
- instructor_id (FK → instructors.instructor_id)

---

**7.3.2.5 ENROLLMENTS (Junction Table)**

**Purpose:** Handles the many-to-many relationship between Students and Courses.

**Why it's critical:** Enrollment is not just a link—it contains state and history.

**Relationship:** Many Students ↔ Many Courses

**Key columns:**

- id (PK)
- student_id (FK → students.student_id)
- course_id (FK → courses.id)
- status (Pending, Enrolled, Waitlisted, Withdrawn, Completed)
- enrollment_date
- Unique constraint on (student_id, course_id)

---

**7.3.2.6 ASSIGNMENTS**

**Purpose:** Represents coursework created by instructors.

**Relationship:** One Course → Many Assignments

**Key columns:**

- id (PK)
- course_id (FK → courses.id)
- title, description
- due_date
- max_points
- submission_type

---

**7.3.2.7 GRADES**

**Purpose:** Stores grading outcomes per student per assignment.

**Relationship:** One Enrollment → Many Grades; One Assignment → Many Grades

**Key columns:**

- id (PK)
- enrollment_id (FK → enrollments.id)
- assignment_id (FK → assignments.id)
- score, letter_grade
- graded_at
- feedback

---

**7.3.2.8 REVIEWS**

**Purpose:** Captures student feedback on completed courses.

**Relationship:** One Student → Many Reviews; One Course → Many Reviews

**Key columns:**

- id (PK)
- student_id (FK → students.student_id)
- course_id (FK → courses.id)
- rating (1–5 stars)
- comment
- created_at

#### 7.3.3 Complete SQL Schema

Below is a clean, production-ready SQL DDL script for creating the SCMS core tables. This is MySQL 8+ compatible, normalized, and enforces referential integrity, constraints, and indexes.

**1. USERS (Base Table)**

```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'INSTRUCTOR', 'STUDENT') NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    profile_picture_url VARCHAR(500),
    phone_number VARCHAR(20),
    address TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL,

    INDEX idx_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_active (is_active)
);
```

**2. STUDENTS (Extends USERS)**

```sql
CREATE TABLE students (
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
```

**3. INSTRUCTORS (Extends USERS)**

```sql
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
```

**4. COURSES**

```sql
CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    credits INT NOT NULL,
    department VARCHAR(100),
    level VARCHAR(50),
    max_capacity INT NOT NULL,
    current_enrollment INT DEFAULT 0,
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED', 'CANCELLED') DEFAULT 'DRAFT',
    instructor_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_courses_instructor
        FOREIGN KEY (instructor_id)
        REFERENCES instructors(instructor_id)
        ON DELETE SET NULL,

    INDEX idx_courses_code (course_code),
    INDEX idx_courses_instructor (instructor_id)
);
```

**5. ENROLLMENTS (Junction Table)**

```sql
CREATE TABLE enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status ENUM(
        'PENDING',
        'ENROLLED',
        'WAITLISTED',
        'WITHDRAWN',
        'COMPLETED'
    ) NOT NULL,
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

    INDEX idx_enrollments_student (student_id),
    INDEX idx_enrollments_course (course_id),
    INDEX idx_enrollments_status (status)
);
```

**6. ASSIGNMENTS**

```sql
CREATE TABLE assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    max_points DECIMAL(5,2) NOT NULL,
    submission_type ENUM('TEXT', 'FILE', 'URL', 'NONE') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_assignments_course
        FOREIGN KEY (course_id)
        REFERENCES courses(id)
        ON DELETE CASCADE,

    INDEX idx_assignments_course (course_id)
);
```

**7. GRADES**

```sql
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
        ON DELETE CASCADE,

    INDEX idx_grades_enrollment (enrollment_id),
    INDEX idx_grades_assignment (assignment_id)
);
```

**8. REVIEWS**

```sql
CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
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

    INDEX idx_reviews_course (course_id),
    INDEX idx_reviews_student (student_id)
);
```
