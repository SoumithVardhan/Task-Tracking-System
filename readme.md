# Task Tracking System

A RESTful backend for collaborative task management, built with **Java 17** and **Spring Boot 3.2**.

## Features

- **User auth** — Register, login, JWT-secured sessions, BCrypt password hashing
- **Task management** — Create, assign, update status (OPEN / IN_PROGRESS / COMPLETED), filter, search
- **Teams** — Create teams, invite members, assign tasks within teams
- **Collaboration** — Comments and file attachments on tasks
- **Swagger UI** — Interactive API docs at `/swagger-ui.html`

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security + JWT (JJWT 0.12) |
| Build | Maven |
| Docs | SpringDoc OpenAPI 3 |

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 14+

### Setup

```bash
# 1. Clone the repo
git clone <repo-url>
cd task-tracking-system

# 2. Create the database
psql -U postgres -c "CREATE DATABASE task_tracker;"

# 3. Configure credentials
# Edit src/main/resources/application.properties:
#   spring.datasource.username=your_pg_user
#   spring.datasource.password=your_pg_password

# 4. Run
./mvnw spring-boot:run
```

Server starts on `http://localhost:8080`.
Swagger UI: `http://localhost:8080/swagger-ui.html`

## API Overview

### Auth (public)
```
POST /api/auth/register   — create account
POST /api/auth/login      — get JWT token
```

### All other endpoints require: `Authorization: Bearer <token>`

```
GET/PUT/DELETE  /api/users/{id}
POST/GET        /api/teams
POST/DELETE     /api/teams/{id}/members
POST/GET/PUT/
PATCH/DELETE    /api/tasks
GET             /api/tasks/search?keyword=fix&status=OPEN
POST/GET/PUT/
DELETE          /api/tasks/{taskId}/comments
POST/GET/DELETE /api/tasks/{taskId}/attachments
```

See `SYSTEM_FLOW.md` for the full architecture overview.

## Project Structure

```
src/main/java/com/tasktracker/
├── controller/       REST controllers
├── service/          Business logic (interfaces + impl/)
├── repository/       Spring Data JPA repositories
├── entity/           JPA entities (User, Team, Task, Comment, Attachment)
├── dto/              Request/Response DTOs
├── security/         JWT filter, provider, UserPrincipal
├── config/           OpenAPI config
├── enums/            TaskStatus, TaskPriority, Role
└── exception/        Custom exceptions + GlobalExceptionHandler
```

## Environment Variables (production)

| Variable | Description |
|---|---|
| `DATABASE_URL` | PostgreSQL JDBC URL |
| `DATABASE_USERNAME` | DB username |
| `DATABASE_PASSWORD` | DB password |
| `JWT_SECRET` | Base64-encoded secret (min 32 bytes) |
