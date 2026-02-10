# SCMS — Student and Course Management System

A full-stack application for managing **students**, **courses**, and **enrollments**. The project follows a PRD (Product Requirements Document) and is structured for clear separation between backend API, frontend UI, and database.

## Goals

- **Manage students**: Create, read, update, and delete student records (e.g. name, email, date of birth).
- **Manage courses**: Maintain a catalog of courses with code, title, description, and credits.
- **Manage enrollments**: Enroll students in courses and record grades.
- **Provide a REST API**: Backend built with Spring Boot for all data operations.
- **Provide a web UI**: React + TypeScript frontend for users to work with the system.
- **Use a defined schema**: Relational database with an initial schema in `/database`.

## Repository structure

| Path        | Description |
|------------|-------------|
| `backend/` | Spring Boot REST API (Java 17+, Maven) |
| `frontend/`| React + TypeScript app (Vite) |
| `database/`| SQL scripts; start with `schema.sql` |
| `docs/`    | PRD and other documentation |

## Quick start

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

API runs at `http://localhost:8080`. For development, H2 in-memory DB is used; configure `application.properties` for your target database and run `database/schema.sql` as needed.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

App runs at `http://localhost:3000` and can proxy API requests to the backend.

### Database

Apply the initial schema (adjust for your DB engine and connection):

```bash
# Example: run schema.sql against your database (PostgreSQL/MySQL/H2, etc.)
psql -U user -d scms -f database/schema.sql
```

## Documentation

- **PRD**: See [docs/PRD.md](docs/PRD.md) for the Product Requirements Document summary (aligned with PRD v2.03).
- **Source PRD**: The full PRD is available as `docs/PRD of Student and Course Management System (SCMS) v 2.03.docx`.

## License

Internal/educational use unless otherwise specified.
