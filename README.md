# TaskFlow

A task and project management platform built as Spring Boot microservices. Teams create organizations, set up projects, add members, and create, assign and track tasks. Event-driven notifications, analytics, search and a Kanban board are planned.

> **Status (31 December 2026): in active development.** The core backend flow (register, log in, organization, project, task) is written. Event-driven and supporting services are not started. It is not production ready.

## Tech stack

| In use | Planned |
|---|---|
| Java 25, Spring Boot 4.2 | Apache Kafka in the services (only a local broker setup exists) |
| Spring Cloud Gateway (Web MVC) | Redis, WebSocket |
| Spring Security, JWT (RS256) | MongoDB (comments) |
| Spring Data JPA, PostgreSQL | Elasticsearch (search) |
| OpenFeign, RestClient | Apache Spark (analytics) |
| Maven | Docker images, Kubernetes, CI/CD, Prometheus, Grafana, ELK |

## Current architecture

```mermaid
flowchart LR
    C[Client] --> G[API Gateway :8080]
    G --> O[Organization :8081]
    G --> P[Project :8082]
    G --> T[Task :8083]
    C -->|login| A[Auth :8085]
    C -->|register| U[User :8084]
    A -->|OpenFeign| U
    P -->|RestClient| O
    T -->|OpenFeign| P
    O --> DB[(PostgreSQL, one database per service)]
    P --> DB
    T --> DB
    U --> DB
```

## Progress

| Component | Status | Done | Remaining |
|---|---|---|---|
| API Gateway | 🟡 Partial | Routes for organization, project and task; JWT validation; CORS; request ID and logging filters | Auth and user routes; pass user identity from the JWT; remove learning routes |
| Auth Service | 🟡 Partial | Login, BCrypt check, RS256 access token | Refresh token, logout |
| User Service | 🟡 Partial | Registration, internal credential lookup | Get and update profile, roles |
| Organization Service | 🟡 Partial | Create and list, add member, membership and role checks | Authorization on member management, workspaces |
| Project Service | 🟡 Partial | Create (owner or admin only), list, add member, membership check | Get by ID, get by user, update, delete |
| Task Service | 🟡 Partial | Create, get, list by project, assign, unassign, change status | Update, delete, list by user, status transition rules, activity log |
| Kanban Service | ⚪ Not started | | Boards, columns, WIP limits |
| Notification Service | ⚪ Not started | | Kafka consumer, WebSocket delivery |
| Analytics Service | ⚪ Not started | | Task, user and project statistics |
| Comment Service | ⚪ Not started | | Comments on tasks and projects |
| Search Service | ⚪ Not started | | Search over tasks, projects and users |
| Frontend | ⚪ Not started | | Web application with Kanban view |
| Testing | 🟡 Minimal | Context-load test per service | Unit and integration tests |
| DevOps | 🟡 Minimal | Docker Compose for Kafka and Kafka UI | Service Dockerfiles, Kubernetes, CI/CD, monitoring |

## Running locally

**Prerequisites:** JDK 25 and PostgreSQL on port 5432.

1. Create the databases:

   ```sql
   CREATE DATABASE taskflow_user_db;
   CREATE DATABASE taskflow_organization;
   CREATE DATABASE taskflow_project;
   CREATE DATABASE taskflow_task_db;
   ```

2. Set your database credentials in each service's `application.properties`.

3. Start each service from its own folder, in this order: `user-service`, `auth-service`, `organization-service`, `project-service`, `task-service`, `api-gateway`.

   ```bash
   ./mvnw spring-boot:run
   ```

Kafka is not needed yet. To try the broker: `docker compose -f docker-compose.kafka.yaml up -d broker`

## API

| Method | Path | Port |
|---|---|---|
| POST | `/api/users/register` | 8084 |
| POST | `/api/auth/login` | 8085 |
| POST, GET | `/api/organizations` | 8080 |
| POST | `/api/organizations/{orgId}/members` | 8080 |
| GET | `/api/organizations/{orgId}/members/{userId}` and `.../role` | 8080 |
| POST, GET | `/api/projects` | 8080 |
| POST | `/api/projects/{projectId}/members` | 8080 |
| GET | `/api/projects/{projectId}/members/{userId}` | 8080 |
| POST | `/api/tasks` | 8080 |
| GET | `/api/tasks/{taskId}` | 8080 |
| GET | `/api/tasks/project/{projectId}` | 8080 |
| POST | `/api/tasks/{taskId}/assignees` | 8080 |
| DELETE | `/api/tasks/{taskId}/assignees/{userId}` | 8080 |
| PATCH | `/api/tasks/{taskId}/status` | 8080 |

Gateway requests need `Authorization: Bearer <token>`. Write operations on organizations (create), projects and tasks also need an `X-User-Id` header for now.

## Known limitations

- `X-User-Id` is supplied by the client and is not checked against the token.
- Backend services do not authenticate direct calls on their own ports.
- Member management in organizations and task reads lack authorization checks.
- Errors such as "not found" or "not authorized" often return HTTP 500.

## Design (target architecture)

These diagrams describe the planned system, not only what is built today.

- [System context](docs/01-HLD/diagrams/01-system-context.png)
- [Microservices architecture](docs/01-HLD/diagrams/02-microservices-architecture.png)
- [Business workflow](docs/01-HLD/diagrams/03-business-workflow.png)
- [Service communication](docs/01-HLD/diagrams/04-service-communication.png)
- [Task assignment sequence](docs/01-HLD/diagrams/05-task-assignment-sequence.png)
- [Kanban workflow](docs/01-HLD/diagrams/06-kanban-workflow.png)

## Roadmap

1. Fix security: secrets, identity from JWT, authorization checks
2. Global exception handling and tests
3. Complete the CRUD APIs
4. Publish task events to Kafka and build the Notification Service
5. Kanban, Comment, Analytics and Search services
6. Frontend, containerization, CI/CD and monitoring
