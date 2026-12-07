# Task Manager API

A production-style Task Manager REST API built with **Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, PostgreSQL, and Docker**.

Users register, log in with JWT auth, and manage their own tasks — with filtering, pagination, validation, and ownership checks so users can only see and edit their own tasks.

## Tech stack

| Layer | Choice |
| --- | --- |
| Language / framework | Java 17, Spring Boot 3.3.5, Maven |
| Auth | Spring Security, BCrypt passwords, JWT (JJWT 0.12) |
| Database | PostgreSQL 16 (Docker), H2 in-memory for tests |
| Tests | JUnit 5, Mockito, MockMvc integration tests |
| Deployment | Multi-stage Dockerfile, docker-compose (app + Postgres) |

## Project structure

```
src/main/java/com/chaaru/taskmanager/
├── TaskManagerApiApplication.java
├── config/          # SecurityConfig, JwtAuthenticationFilter
├── security/        # JwtService, CustomUserDetailsService
├── model/           # User, Task, TaskStatus, TaskPriority
├── repository/      # UserRepository, TaskRepository
├── dto/             # Register/Login/Task request & response DTOs
├── service/         # AuthService, TaskService
├── controller/      # AuthController, TaskController
└── exception/       # GlobalExceptionHandler, ResourceNotFoundException
src/test/java/com/chaaru/taskmanager/
├── service/         # TaskServiceTest (Mockito unit tests)
└── controller/      # TaskControllerIntegrationTest, AuthIntegrationTest (MockMvc + H2)
```

## Quick start — Docker (recommended)

```bash
cp .env.example .env   # optional: change the DB password / JWT secret
docker compose up --build
```

The API is then available at `http://localhost:8080`.

## Run locally (without Docker)

Requires Java 17, Maven, and a PostgreSQL instance on `localhost:5432`
(database `taskdb`, user `taskuser`, password `taskpass` — or set
`DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` env vars).

```bash
mvn spring-boot:run
```

## Run the tests

```bash
mvn test
```

Tests use the `test` profile with an in-memory H2 database — no Postgres needed.

## API endpoints

All `/api/tasks` endpoints require `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/auth/register` | Register a user, returns a JWT |
| POST | `/api/auth/login` | Log in, returns a JWT |
| GET | `/api/tasks` | List own tasks — `?status=TODO&priority=HIGH&page=0&size=20&sort=createdAt,desc` |
| GET | `/api/tasks/{id}` | Get one task |
| POST | `/api/tasks` | Create a task |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task (204 No Content) |

Task fields: `title` (required), `description`, `status` (`TODO`, `IN_PROGRESS`, `DONE`),
`priority` (`LOW`, `MEDIUM`, `HIGH`), `dueDate` (ISO date, today or later).

## curl examples

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"chaaru","email":"chaaru@example.com","password":"password123"}'

# Log in and save the token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"chaaru","password":"password123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

# Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Ship the API","description":"Finish README and tests","priority":"HIGH","dueDate":"2026-12-10"}'

# List tasks, filtered by status
curl "http://localhost:8080/api/tasks?status=TODO" -H "Authorization: Bearer $TOKEN"

# Update a task
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Ship the API","status":"IN_PROGRESS","priority":"HIGH"}'

# Delete a task
curl -X DELETE http://localhost:8080/api/tasks/1 -H "Authorization: Bearer $TOKEN"
```

## Architecture notes

- **Stateless auth:** every request is authenticated by the JWT filter; no server-side sessions. Passwords are BCrypt-hashed, never stored in plain text.
- **Ownership:** `TaskService` always scopes queries by the authenticated user (`findByIdAndOwner`). A task owned by someone else returns 404, not 403, so one user cannot probe another's task IDs.
- **Validation & errors:** bean validation on DTOs (`@NotBlank`, `@Email`, `@FutureOrPresent`, …) plus a global exception handler returning consistent JSON error bodies with proper status codes (400 / 404 / 401 / 403 / 500).
- **Pagination:** list endpoints return a Spring `Page` (content, totalElements, totalPages, …) with sensible defaults (`size=20`, sorted by `createdAt` desc).
- **Environments:** `application.properties` reads everything from env vars with local defaults; tests override the datasource with H2 via `application-test.properties`.

## Environment variables

| Variable | Default | Description |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/taskdb` | JDBC URL |
| `DATABASE_USER` / `DATABASE_PASSWORD` | `taskuser` / `taskpass` | DB credentials |
| `JWT_SECRET` | built-in dev secret | Base64 secret, ≥ 256 bits — **change in production** |
| `JWT_EXPIRATION_MS` | `86400000` (24 h) | Token lifetime |
| `PORT` | `8080` | HTTP port |

## Next steps / ideas

- Refresh tokens and logout / token revocation
- Task sharing and collaboration
- Due-date reminders, search, and tags
- CI with GitHub Actions (build + test on every push)
- Flyway migrations instead of `ddl-auto: update`
