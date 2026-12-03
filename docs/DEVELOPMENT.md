# Development Progress

## Current phase

**Phase 0 — Project Foundation** (structure and configuration only)

Feature work has **not** started. Authentication, tasks, scheduling, reminders,
and analytics are deliberately absent.

## Phase 0 checklist

| Item | Status | Notes |
|---|---|---|
| Initialize monorepo | Done | Git repository at the project root. |
| Frontend scaffold (React + TypeScript + Vite) | Done | `frontend/` with Tailwind, Router, TanStack Query, Axios, Zod, Recharts, Lucide. |
| Backend scaffold (Spring Boot + Maven) | Done | `backend/pom.xml`, Java 21 target, Spring Boot 3.3.5. |
| MySQL configuration | Configured | `application.yml` reads environment variables. |
| Flyway configuration | Done | `V1__initial_schema.sql` defines the initial schema. |
| API communication | Done | Vite proxy for `/api` and `/actuator`; shared Axios client. |
| Health endpoint | Done | `GET /api/v1/health` and Actuator `/actuator/health`. |
| Design tokens | Done | Light and dark palettes, type scale, and radius as CSS variables in `frontend/src/index.css`. See `docs/design/NOTES.md`. |
| Verify database connectivity | **Pending** | Requires MySQL running with the `dayflow_db` database and credentials. |

## Environment notes

The following gaps were found on the current development machine. They do not
change the approved stack; they must be resolved before the foundation can be
fully verified.

| Requirement | Found | Action |
|---|---|---|
| Java 21 LTS | Java **26.0.2** | Install JDK 21 and select it for the backend. The project compiles with `--release 21`, but Spring Boot 3.3.x is not validated on JDK 26. |
| Maven 3.9+ | **Not installed** | Install Maven, or open `backend/` in an IDE with bundled Maven. A Maven Wrapper can be added once Maven is available. |
| MySQL 8.4 LTS | MySQL **8.0.46** | The schema is compatible with 8.0, but the approved target is 8.4. Upgrade when practical. |
| Node.js 20+ | Node **26.13.1** | Compatible. |
| npm 10+ | npm **11.20.0** | Compatible. |

## Verification commands

Once the prerequisites are available:

```bash
# Backend
cd backend
mvn test
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Frontend
cd frontend
npm install
npm run typecheck
npm test
npm run dev
```

Expected Phase 0 results:

- `mvn test` passes `HealthControllerTest`.
- Backend starts and Flyway applies `V1`.
- `GET /api/v1/health` returns the success envelope.
- Frontend builds, its smoke test passes, and the foundation shell reports the
  backend as connected.

## What was created in Phase 0

### Root

- `AGENTS.md`, `README.md`, `.gitignore`, `.env.example`

### Frontend

- `package.json`, `vite.config.ts`, `tsconfig.json`, `tailwind.config.js`,
  `postcss.config.js`, `index.html`, `.env.example`
- `public/favicon.svg`
- `src/main.tsx`, `src/App.tsx`, `src/index.css`, `src/vite-env.d.ts`
- `src/services/apiClient.ts`, `src/services/healthService.ts`
- `src/types/api.ts`
- `src/test/setup.ts`, `src/App.test.tsx`
- Documented empty feature directories with `.gitkeep`

### Backend

- `pom.xml`
- `application.yml`, `application-dev.yml`
- `DayFlowApplication.java`
- `common/api/ApiResponse.java`, `common/api/ApiErrorResponse.java`,
  `common/api/GlobalExceptionHandler.java`
- `common/config/WebConfig.java`
- `health/HealthController.java`
- `db/migration/V1__initial_schema.sql`
- `scripts/create-database.sql`
- `health/HealthControllerTest.java`

### Documentation

- `docs/DECISIONS.md`, `docs/API.md`, `docs/DATABASE.md`,
  `docs/DEVELOPMENT.md`
- `docs/adr/0001-monorepo-and-modular-monolith.md`
- `docs/adr/0002-authentication-token-strategy.md`
- `docs/design/NOTES.md` — design direction, tokens, and rejected alternatives
- `docs/design/phase0-{light,dark,mobile}.png` — reference renders of the shell

## Next step

Complete the Phase 0 verification (database connectivity, backend tests, frontend
build and smoke test). After explicit approval, begin **Phase 1 — Authentication
and user isolation**.
