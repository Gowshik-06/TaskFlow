# AGENTS.md

# DayFlow — AI Agent Instructions

## 1. Project Overview

**Project Name:** DayFlow  
**Project Type:** Personal & Academic Productivity Management System  
**Application:** Multi-user responsive web application  
**Architecture:** Modular Monolith with Layered Backend Architecture  
**Repository Structure:** Monorepo

### About DayFlow

DayFlow is a productivity management application designed to help users organize their personal tasks, academic activities, daily schedules, deadlines and productivity.

The application provides a centralized workspace where users can manage their daily activities, plan their time, track progress and receive reminders.

DayFlow must be developed as a real, usable software product rather than a static dashboard or demonstration project.

### Main Objectives

- Help users organize personal and academic tasks.
- Provide daily and weekly scheduling.
- Manage assignments, examinations, projects, lab records and seminars.
- Track task completion and deadlines.
- Provide reminders and notifications.
- Display accurate productivity analytics.
- Support multiple independent user accounts.
- Provide a responsive and accessible user interface.

### Target Users

Students and individuals who need a centralized platform for personal productivity and academic planning.

---

## 2. Approved Technology Stack

The following technology stack is approved and must not be changed without explicit permission.

### Frontend

| Technology | Purpose |
|---|---|
| React | UI development |
| TypeScript | Type safety |
| Vite | Development server and build tool |
| Tailwind CSS | Styling |
| React Router | Navigation and routing |
| TanStack Query | Server state management |
| Axios | HTTP communication |
| React Hook Form | Form management |
| Zod | Schema validation |
| Recharts | Charts and analytics |
| Lucide React | Icons |

### Backend

| Technology | Purpose |
|---|---|
| Java 21 LTS | Backend programming language |
| Spring Boot | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access |
| Spring Security | Authentication and authorization |
| Hibernate | ORM |
| Spring Validation | Request validation |
| Spring Boot Actuator | Application health monitoring |
| Flyway | Database migrations |
| Maven | Dependency and build management |

Use a stable Spring Boot version compatible with Java 21. Record exact dependency versions in the project configuration and documentation.

### Database

| Technology | Purpose |
|---|---|
| MySQL 8.4 LTS | Relational database |
| InnoDB | Database storage engine |
| Flyway | Schema version control |

Database name:

`dayflow_db`

### Testing

**Frontend**
- Vitest
- React Testing Library
- Playwright

**Backend**
- JUnit 5
- Spring Boot Test
- Mockito
- MySQL integration testing

Use a dedicated MySQL test database or Testcontainers when a Docker-compatible runtime is available. Do not assume H2 behaves identically to MySQL.

---

## 3. Application Architecture

DayFlow follows a **Monorepo + Modular Monolith** architecture.

The frontend and backend are maintained in one Git repository but remain separate applications.

### Architecture overview

```text
                 DAYFLOW APPLICATION
                         |
              +----------+----------+
              |                     |
          FRONTEND               BACKEND
              |                     |
       React + TypeScript       Spring Boot
              |                     |
       React Components         REST Controllers
              |                     |
       Services / Hooks          Service Layer
              |                     |
       Axios + Query             Repository Layer
              |                     |
              +------ REST API -----+
                                    |
                                 Hibernate
                                    |
                                  MySQL
```

### Architectural rules

- Keep frontend and backend responsibilities separate.
- Use REST APIs for frontend-backend communication.
- Keep backend business logic inside service classes.
- Keep database access inside repositories.
- Do not expose database entities directly through APIs.
- Use DTOs for API requests and responses.
- Use Flyway for database schema changes.
- Maintain clear feature-based module boundaries.
- Do not introduce microservices.

---

## 4. Repository Structure

Maintain the following structure as the project develops.

```text
DayFlow/
│
├── AGENTS.md
├── README.md
├── .gitignore
├── .env.example
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   │   ├── common/
│   │   │   ├── layout/
│   │   │   ├── dashboard/
│   │   │   ├── tasks/
│   │   │   ├── scheduler/
│   │   │   ├── academic/
│   │   │   ├── notifications/
│   │   │   └── forms/
│   │   │
│   │   ├── pages/
│   │   ├── services/
│   │   ├── hooks/
│   │   ├── contexts/
│   │   ├── types/
│   │   ├── schemas/
│   │   ├── utils/
│   │   └── routes/
│   │
│   ├── package.json
│   └── vite.config.ts
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   │       └── db/migration/
│   │   │
│   │   └── test/
│   └── pom.xml
│
└── docs/
    ├── DECISIONS.md
    ├── API.md
    ├── DATABASE.md
    ├── DEVELOPMENT.md
    └── adr/
```

Do not generate every folder or module unnecessarily during initial setup. Create folders when they are required by the approved implementation phase.

---

## 5. Main Application Modules

DayFlow consists of the following modules.

### 5.1 Authentication and User Management

- User registration.
- Login and logout.
- JWT authentication.
- Refresh-token rotation.
- User profile management.
- Password change and reset.
- User settings.
- User-specific data isolation.

### 5.2 Dashboard

- Personalized greeting.
- Today's task overview.
- Total tasks.
- Completed tasks.
- Pending tasks.
- Overdue tasks.
- Upcoming deadlines.
- Quick task creation.
- Daily and weekly progress widgets when their supporting phases are complete.

Dashboard data must come from real backend APIs.

### 5.3 Task Management

- Create, view, update and delete tasks.
- Task priorities: Low, Medium and High.
- Task statuses: Pending, In Progress and Completed.
- Default and custom categories.
- Start dates and deadlines.
- Search, filtering, sorting and pagination.
- Today, Upcoming, Completed and Overdue views.

Default categories:

- Personal
- Academic
- Work
- Project
- Other

Users can create and manage their own custom categories.

### 5.4 Daily Scheduler

- Daily calendar.
- Weekly calendar.
- Time-slot scheduling.
- Multiple sessions per task.
- Unscheduled tasks.
- Rescheduling.
- Schedule conflict detection.

### 5.5 Academic Planner

- Subjects.
- Assignments.
- Examinations.
- Academic projects.
- Lab records.
- Seminars.
- Submission deadlines.

Academic activities must integrate with the central task-management system. Do not create a duplicate task system.

### 5.6 Reminders and Notifications

- Task reminders.
- Deadline reminders.
- In-app notifications.
- Read/unread status.
- Mark as read.
- Mark all as read.
- Notification history.

### 5.7 Progress Tracking

- Daily productivity.
- Weekly productivity.
- Monthly productivity.
- Task completion statistics.
- Overdue counts.
- Category-based progress.
- Completion trends.

### 5.8 Settings

- User profile.
- Password management.
- Light and dark themes.
- Timezone.
- Notification preferences.
- Week-start preference.

### 5.9 Workspaces, Projects and Kanban

Collaboration scope added by the TaskFlow extension. Personal and academic
features remain available; this module adds shared work on top of them.

- Workspaces containing projects.
- Workspace membership with roles: OWNER, ADMIN, MEMBER.
- Projects within a workspace.
- A Kanban board per project: To Do, In Progress, Done.
- Task assignment to workspace members.
- Board ordering within a column.
- Member management.

Kanban columns map onto the existing task statuses (PENDING, IN_PROGRESS,
COMPLETED). Do not add a second status field for the board.

Tenancy follows ADR 0003: projects and tasks are workspace-scoped, while
settings, categories, subjects, schedules, reminders and notifications remain
user-scoped.

---

## 6. Authentication and Multi-User Rules

Approved authentication architecture:

**In-memory access token + HttpOnly refresh-token cookie.**

Rules:

- Keep access tokens in memory only.
- Never store access or refresh tokens in localStorage or sessionStorage.
- Store only hashed refresh tokens in MySQL.
- Use Secure, HttpOnly and appropriate SameSite cookie settings in production.
- Rotate refresh tokens.
- Revoke refresh tokens on logout.
- Apply CSRF protection to cookie-authenticated operations.
- Use Spring Security for authentication and authorization.

### User data isolation

Every user-owned resource must belong to an authenticated user.

The authenticated user ID must come from the Spring Security context, never from a client-submitted user ID.

Use ownership-scoped database queries.

Example:

`findByIdAndUserId(taskId, currentUserId)`

A user must never be able to read, modify or delete another user's:

- Tasks
- Categories
- Subjects
- Schedules
- Reminders
- Notifications
- Settings

Security must be enforced by the backend and database relationships, not just frontend visibility.

### Workspace data isolation

For workspace-scoped resources, membership replaces ownership as the
authorization predicate (ADR 0003).

- Resolve the caller's membership from the security context on every
  workspace-scoped request. Never accept a workspace ID or role from the client
  as authority.
- A member may act within a workspace according to their role; no one may act
  outside their workspaces.
- Return `404`, not `403`, for a resource outside the caller's workspaces, so
  existence is not leaked.
- `tasks.user_id` is `created_by`. It records authorship and never authorizes
  access (D-022).
- Cross-workspace references must be impossible in the database, not only in
  service code.

---

## 7. Database Guidelines

Database:

`dayflow_db`

Initial tables (Flyway `V1`):

1. users
2. user_settings
3. refresh_tokens
4. categories
5. tasks
6. task_schedules
7. subjects
8. reminders
9. notifications

Workspace tenancy tables (Flyway `V2`, see ADR 0003):

10. workspaces
11. workspace_members
12. projects

`tasks` additionally gains `workspace_id`, `project_id`, `assignee_id` and
`board_position`. Its `user_id` column becomes `created_by` in meaning (D-022);
the column name is unchanged to avoid a destructive rename.

Important rules:

- Use Flyway migrations for every schema change.
- Use foreign keys and appropriate indexes.
- Use composite ownership constraints wherever necessary.
- Prevent cross-user references.
- Validate data in both service logic and database constraints.
- Do not silently introduce new database fields.
- Update `docs/DATABASE.md` when schema changes are approved.
- Store instants in UTC.
- Use the user's IANA timezone for date-based calculations and display.
- Handle task and schedule deletion without leaving orphaned records.

Academic tasks should use the central `tasks` table with `subject_id` and `task_type`.

---

## 8. API Development Guidelines

API base path:

`/api/v1/`

Use RESTful endpoint naming.

Example:

```text
GET     /api/v1/tasks
POST    /api/v1/tasks
GET     /api/v1/tasks/{id}
PUT     /api/v1/tasks/{id}
PATCH   /api/v1/tasks/{id}/status
DELETE  /api/v1/tasks/{id}
```

Use a consistent response structure:

```json
{
  "success": true,
  "message": "Request completed successfully",
  "data": {}
}
```

Use consistent error responses and appropriate HTTP status codes.

Pagination:

- Default page: 0
- Default page size: 20
- Maximum page size: 100
- Sorting fields must be allowlisted.

Document API changes in `docs/API.md`.

Do not implement future-phase APIs before their phase is approved.

---

## 9. UI/UX DESIGN GUIDELINES

### Design direction

DayFlow should look like a real productivity SaaS application.

Design references for inspiration:

- Todoist
- Linear
- TickTick
- Notion

Do not copy their interfaces.

### Design characteristics

- Minimal and clean.
- Professional and natural.
- Comfortable spacing.
- Clear typography.
- Consistent components.
- Easy navigation.
- Responsive layouts.
- Accessible interactions.
- Practical information hierarchy.

### Light theme palette

| Token | Color |
|---|---|
| Background | #F7F8F7 |
| Surface | #FFFFFF |
| Primary | #176B63 |
| Primary hover | #12564F |
| Text | #252925 |
| Secondary text | #5F6761 |
| Border | #E5E9E5 |
| Success | #237A59 |
| Warning | #875600 |
| Danger | #B42318 |

### Dark theme palette

Defined in `frontend/src/index.css` and applied through the `dark` class.

| Token | Color |
|---|---|
| Background | #121513 |
| Surface | #181C19 |
| Raised surface | #1F2420 |
| Primary | #4FB3A6 |
| Primary hover | #6AC7BB |
| Text | #E8EBE7 |
| Secondary text | #9AA39C |
| Border | #2A302B |
| Border strong | #3A423C |
| Success | #4FA37B |
| Warning | #D9A441 |
| Danger | #F0776A |

Contrast ratios against the theme background are recorded in `index.css` and
must stay at or above WCAG 2.2 AA when either palette changes.

### Typography and spacing

- UI and body font: Inter.
- Display font: Literata, reserved for page titles and the wordmark only.
  Adding any further typeface requires approval.
- Page titles: 24–28px.
- Section headings: 18–20px.
- Body: 14–16px.
- Use a 4px-based spacing scale.
- Standard inputs: 42–44px.
- Standard buttons: 40–44px.
- Standard card radius: 10–14px.

### Accessibility

Target WCAG 2.2 AA.

- Normal text contrast: at least 4.5:1.
- Large text and relevant UI components: at least 3:1.
- Keyboard accessibility.
- Visible focus indicators.
- Semantic HTML.
- Accessible forms and dialogs.
- Do not rely only on colors to communicate status.

### Avoid

- Generic AI-generated dashboard layouts.
- Excessive gradients.
- Purple and blue gradient clichés.
- Glassmorphism.
- Excessive rounded cards.
- Unnecessary animations.
- Fake charts and statistics.
- Decorative buttons without functionality.
- Emoji-based navigation.
- Identical card layouts for every section.
- Placeholder data in completed functionality.

Every implemented interactive component must have a working action and appropriate loading, empty, success and error states.

---

## 10. DEVELOPMENT PHASES

Development must follow this order. One phase at a time; do not start the next
phase without explicit approval.

| Phase | Scope | Status |
|---|---|---|
| Phase 0 | Project foundation | Complete |
| Phase 1 | Database foundation: workspace tenancy schema | In progress |
| Phase 2 | Backend foundation and authentication | Not started |
| Phase 3 | Workspaces, membership and roles | Not started |
| Phase 4 | Projects | Not started |
| Phase 5 | Tasks, status and Kanban ordering | Not started |
| Phase 6 | Frontend foundation | Not started |
| Phase 7 | Frontend features | Not started |
| Phase 8 | Frontend and backend integration | Not started |
| Phase 9 | Testing and security | Not started |
| Phase 10 | Final SaaS validation and deployment | Not started |

### Phase 0 — Foundation

- Initialize monorepo.
- Configure React and Vite.
- Configure Spring Boot and Maven.
- Configure MySQL.
- Configure Flyway.
- Establish API communication.
- Add health endpoint.
- Verify database connectivity.

Do not start feature development until the foundation is verified.

### Phase 1 — Database Foundation

Add the workspace tenancy schema required by ADR 0003: `workspaces`,
`workspace_members`, `projects`, and the `tasks` columns `workspace_id`,
`project_id`, `assignee_id` and `board_position`. Composite workspace foreign
keys, role constraints, and query-oriented indexes. Produce the matching JPA
entities and repository interfaces, with no service or controller code, so
Hibernate validation can be run against the migration in Phase 2.

### Phase 2 — Backend Foundation and Authentication

Register, login, logout, token refresh, profile management and user isolation.
Layered structure (controller, service, repository, DTO), environment-based
configuration, session management, centralized exception handling, health checks
and API documentation.

### Phase 3 — Workspaces, Membership and Roles

Workspace CRUD, membership management and role checks (OWNER, ADMIN, MEMBER).
Membership resolution becomes the authorization path for everything that
follows.

### Phase 4 — Projects

Project CRUD within a workspace, archived state, pagination, filtering and
ownership enforcement.

### Phase 5 — Tasks, Status and Kanban

Task CRUD scoped to a workspace and project, assignment to members, status
transitions mapped to board columns, and `board_position` ordering within a
column.

### Phase 6 — Frontend Foundation

Routing, layout, reusable components, API client, environment configuration,
responsive shell, and loading, empty and error states.

### Phase 7 — Frontend Features

Dashboard, workspace and project views, Kanban board, task creation and editing
forms, status management, responsive layouts.

### Phase 8 — Integration

Connect every view to the real API. Remove mock data. Verify project and task
CRUD, board moves and error handling end to end.

### Phase 9 — Testing and Security

Unit, integration, API, end-to-end and authorization tests. Dependency scanning,
static analysis, injection assessment, secret-exposure checks and OWASP review.
Fix findings and re-run.

### Phase 10 — Final SaaS Validation

Full verification of connectivity, persistence, authentication, tenant
isolation, responsive UI and configuration. Deployment documentation and
`.env.example`.

### Deferred modules

Scheduled but not part of the SaaS core, and not to be started before Phase 10
passes: daily/weekly scheduler, academic planner, reminder and notification
processing, and progress analytics. They build on the same `tasks` table and
must not fork a second task subsystem.

---

## 11. AGENT DEVELOPMENT RULES

Every AI coding agent working on DayFlow must follow these rules.

### Before coding

1. Read this `AGENTS.md`.
2. Read the relevant project documentation.
3. Inspect the existing repository.
4. Identify the currently approved development phase.
5. Understand the existing implementation before modifying files.
6. Present a plan for significant changes.
7. Wait for approval when required by the Master Development Prompt.

### During coding

1. Follow the approved stack.
2. Follow existing coding conventions.
3. Write clean, readable and maintainable code.
4. Use reusable frontend components.
5. Keep backend layers separate.
6. Validate incoming API data.
7. Enforce user ownership.
8. Use database migrations for schema changes.
9. Handle errors properly.
10. Avoid unnecessary dependencies.
11. Do not rewrite working modules without justification.
12. Do not implement features from later phases without approval.

### After coding

1. Run relevant tests.
2. Verify the actual implementation.
3. Check for broken functionality.
4. Review affected files.
5. Update relevant documentation.
6. Report completed work and remaining issues.
7. Never claim unverified functionality works.

### Required implementation report

After each approved task, provide:

- Summary of implementation.
- Files created.
- Files modified.
- Database changes.
- API changes.
- Tests executed.
- Test results.
- Known issues.
- Remaining work.

---

## 12. PERFORMANCE AND QUALITY

Performance target:

- Aim for p95 API response time under 500ms for ordinary dashboard and task-list requests under a documented test workload.

Quality requirements:

- Avoid N+1 queries.
- Use pagination for large collections.
- Use appropriate database indexes.
- Keep frontend components efficient.
- Handle API failures gracefully.
- Maintain data integrity.
- Avoid unnecessary complexity.
- Test critical business rules.
- Verify security boundaries.

Measure performance instead of assuming it.

---

## 13. DOCUMENTATION

Maintain these files:

| File | Purpose |
|---|---|
| AGENTS.md | Permanent AI agent instructions |
| README.md | Project overview and setup |
| docs/DECISIONS.md | Technical decisions |
| docs/API.md | API documentation |
| docs/DATABASE.md | Database schema and rules |
| docs/DEVELOPMENT.md | Development progress |
| docs/adr/ | Architecture decision records |

Update documentation whenever an approved architectural or implementation decision changes.

---

## 14. CURRENT DEVELOPMENT STATUS

The project must be developed phase by phase.

Current approved starting point:

**Phase 0 — Project Foundation**

Before implementation:

1. Inspect the repository.
2. Read this file.
3. Read the Master Development Prompt.
4. Present the Phase 0 implementation plan.
5. Identify dependencies and risks.
6. Explain the folder structure and configuration.
7. Wait for explicit user approval.

Do not start implementing later modules.

---

## FINAL PRINCIPLE

Build DayFlow as a real, secure, maintainable and user-friendly productivity application.

Prioritize:

1. Correct functionality.
2. Secure multi-user architecture.
3. Database integrity.
4. Good user experience.
5. Maintainable code.
6. Accessibility.
7. Testing and reliability.

Do not prioritize generating large amounts of code over building a working product.

**Understand first. Plan carefully. Implement incrementally. Test honestly.**
