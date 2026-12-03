# DayFlow

DayFlow is a personal and academic productivity management application. It gives
students and individuals one workspace to plan daily schedules, manage tasks and
academic activities, track deadlines, receive reminders, and review productivity.

This repository is the **monorepo** for the DayFlow frontend and backend.

> **Development status:** Phase 1 — Database foundation (workspace tenancy).
> The collaboration schema and its JPA entities exist, but authentication, task
> APIs, scheduling, reminders, and analytics are intentionally **not implemented
> yet**. See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

---

## Architecture

DayFlow is a **modular monolith** with a layered Spring Boot backend and a
separate React single-page frontend.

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

- Frontend and backend are separate applications in one Git repository.
- Communication happens only through REST APIs under `/api/v1/`.
- Business logic lives in service classes; database access lives in repositories.
- Entities are never exposed directly through APIs; DTOs are used.
- Schema changes are managed exclusively by Flyway migrations.
- No microservices.

## Approved stack

| Layer | Technologies |
|---|---|
| Frontend | React, TypeScript, Vite, Tailwind CSS, React Router, TanStack Query, Axios, React Hook Form, Zod, Recharts, Lucide React |
| Backend | Java 21 LTS, Spring Boot, Spring Web, Spring Data JPA, Spring Security, Hibernate, Spring Validation, Spring Boot Actuator, Flyway, Maven |
| Database | MySQL 8.4 LTS, InnoDB |
| Testing | Vitest, React Testing Library, Playwright (frontend); JUnit 5, Spring Boot Test, Mockito, MySQL integration tests (backend) |

Exact versions are recorded in `frontend/package.json` and `backend/pom.xml`.

## Repository layout

```text
DayFlow/
├── AGENTS.md                 Permanent AI agent instructions
├── README.md                 This file
├── .gitignore
├── .env.example              Root environment template (backend / database)
│
├── frontend/                 React + TypeScript + Vite application
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/       Feature and layout components
│   │   ├── pages/
│   │   ├── services/         API clients
│   │   ├── hooks/
│   │   ├── contexts/
│   │   ├── types/
│   │   ├── schemas/          Zod schemas
│   │   ├── utils/
│   │   └── routes/
│   ├── package.json
│   └── vite.config.ts
│
├── backend/                  Spring Boot + Maven application
│   ├── scripts/
│   ├── src/main/java/com/dayflow/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/     Flyway migrations
│   ├── src/test/java/com/dayflow/
│   └── pom.xml
│
└── docs/
    ├── DECISIONS.md
    ├── API.md
    ├── DATABASE.md
    ├── DEVELOPMENT.md
    └── adr/
```

## Prerequisites

| Tool | Required version | Notes |
|---|---|---|
| JDK | **21 LTS** | Required by the approved stack. |
| Maven | 3.9+ | Not installed system-wide. A portable 3.9.9 copy was used from `%TEMP%` for verification; see [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md). |
| Node.js | 20+ | Node 26 is installed locally. |
| npm | 10+ | |
| MySQL | **8.4 LTS** | MySQL 8.0 is compatible with the schema; 8.4 is the approved target. |
| Git | Any recent version | |

## Local setup

### 1. Create the database

Run as a MySQL administrator:

```sql
CREATE DATABASE IF NOT EXISTS dayflow_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
```

Create a dedicated application user, then grant privileges on `dayflow_db`.
The convenience script at `backend/scripts/create-database.sql` shows the full
example. Change the placeholder password before use.

### 2. Configure environment

```bash
# From the repository root
cp .env.example .env
cp frontend/.env.example frontend/.env
```

Update `.env` with your MySQL credentials. Never commit `.env`.

### 3. Start the backend

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Flyway applies `db/migration/V1__initial_schema.sql` and
`db/migration/V2__workspace_tenancy.sql` on first start.
The API listens on `http://localhost:8080`.

Health checks:

- `GET http://localhost:8080/api/v1/health` — application envelope.
- `GET http://localhost:8080/actuator/health` — Spring Boot Actuator (database
  details are visible in the `dev` profile only).

### 4. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

The app runs on `http://localhost:5173`. Vite proxies `/api` and `/actuator`
to `http://localhost:8080`.

## Scripts

### Frontend (`frontend/`)

| Command | Purpose |
|---|---|
| `npm run dev` | Start the Vite dev server |
| `npm run build` | Type-check and build for production |
| `npm run preview` | Preview the production build |
| `npm run typecheck` | Run TypeScript without emitting |
| `npm test` | Run Vitest once |
| `npm run test:watch` | Run Vitest in watch mode |

### Backend (`backend/`)

| Command | Purpose |
|---|---|
| `mvn spring-boot:run` | Start the API |
| `mvn test` | Run backend tests |
| `mvn package` | Build the executable JAR |

## Documentation

| File | Purpose |
|---|---|
| [AGENTS.md](AGENTS.md) | Permanent AI agent instructions |
| [docs/DECISIONS.md](docs/DECISIONS.md) | Technical decisions |
| [docs/API.md](docs/API.md) | API conventions and endpoints |
| [docs/DATABASE.md](docs/DATABASE.md) | Schema and database rules |
| [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) | Phase progress and environment notes |
| [docs/adr/](docs/adr/) | Architecture decision records |

## Development rules

- Development follows the approved phase order. Do not implement later-phase
  features without approval.
- Every user-owned resource is scoped to the authenticated user. Ownership is
  enforced by the backend and database, never by frontend visibility alone.
- Workspace-scoped resources are authorized by membership resolved from the
  security context, never by a workspace ID or role sent by the client.
- Schema changes require a new Flyway migration and an update to
  `docs/DATABASE.md`.
- API changes require an update to `docs/API.md`.
- Never claim unverified functionality works.

See [AGENTS.md](AGENTS.md) for the complete rules.
