# Task Tracking System — Architecture Overview

## Tech Stack
- **Java 17** + **Spring Boot 3.2**
- **PostgreSQL** — relational database
- **Spring Data JPA** — ORM / repository layer
- **Spring Security + JWT** — stateless authentication
- **Maven** — build & dependency management

---

## Core Entities

```
User ──< Team (many-to-many via team_members)
Team ──< Task (one-to-many)
Task ──< Comment (one-to-many)
Task ──< Attachment (one-to-many)
User ──< Task (assignee / createdBy)
```

---

## Authentication Flow

```
POST /api/auth/register  →  BCrypt hash password  →  save User  →  issue JWT
POST /api/auth/login     →  verify credentials    →  issue JWT

Every subsequent request:
  Authorization: Bearer <token>
        ↓
  JwtAuthenticationFilter validates token
        ↓
  Sets SecurityContext with UserPrincipal (userId, role)
```

---

## API Endpoints

| Resource       | Endpoints |
|----------------|-----------|
| **Auth**       | `POST /api/auth/register`, `POST /api/auth/login` |
| **Users**      | `GET /api/users`, `GET /api/users/me`, `PUT /api/users/{id}`, `DELETE /api/users/{id}` |
| **Teams**      | `POST/GET /api/teams`, `GET /api/teams/my`, `PUT/DELETE /api/teams/{id}` |
| **Members**    | `POST /api/teams/{id}/members`, `DELETE /api/teams/{id}/members/{userId}` |
| **Tasks**      | `POST/GET /api/tasks`, `GET /api/tasks/my`, `GET /api/tasks/search?keyword=&status=` |
|                | `PUT /api/tasks/{id}`, `PATCH /api/tasks/{id}/status`, `DELETE /api/tasks/{id}` |
| **Comments**   | `POST/GET /api/tasks/{taskId}/comments`, `PUT/DELETE /api/tasks/{taskId}/comments/{id}` |
| **Attachments**| `POST/GET /api/tasks/{taskId}/attachments`, `DELETE /api/tasks/{taskId}/attachments/{id}` |

---

## Request/Response Flow

```
HTTP Request
    → JwtAuthenticationFilter (validate token, set auth context)
    → Controller (validate request DTO with @Valid)
    → Service (business logic + authorization checks)
    → Repository (JPA query to PostgreSQL)
    → DTO mapped from Entity
    → HTTP Response
```

Errors are handled centrally by `GlobalExceptionHandler` and return:
```json
{ "status": 404, "message": "Task not found with id: 5", "path": "/api/tasks/5", "timestamp": "..." }
```

---

## Authorization Rules

| Action | Who can do it |
|--------|---------------|
| Update/delete user | Only the user themselves |
| Update/delete team | Team owner only |
| Add/remove members | Team owner only |
| Update/delete task | Task creator only |
| Update task status | Task creator or assignee |
| Edit/delete comment | Comment author only |
| Delete attachment | Uploader only |

---

## Running Locally

```bash
# 1. Create PostgreSQL database
createdb task_tracker

# 2. Update credentials in application.properties if needed

# 3. Run
./mvnw spring-boot:run

# Swagger UI available at:
# http://localhost:8080/swagger-ui.html
```
