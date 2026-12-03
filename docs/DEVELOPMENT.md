# Development Progress

## Current phase

**Phase 1 — Database foundation: workspace tenancy** (approved 2026-12-03)

Phase 0 is complete. Phase 1 writes the schema and the JPA persistence layer for
the collaboration scope. It contains **no** service, controller, security or
frontend feature code.

Earlier module list still stands: authentication, scheduling, reminders and
analytics are not implemented.

## Phase 1 checklist

| Item | Status | Notes |
|---|---|---|
| ADR 0003 — workspace tenancy | Done | `docs/adr/0003-workspace-tenancy.md` |
| Decision log D-021 … D-029 | Done | `docs/DECISIONS.md` |
| `V2__workspace_tenancy.sql` | Done | `workspaces`, `workspace_members`, `projects`, task scope columns, indexes, composite FKs |
| JPA entities | Done | `user`, `workspace`, `project`, `task` packages |
| Repository interfaces | Done | Workspace-scoped finders only |
| Tester Agent: schema, relationships, constraints | Done | MySQL 8.0.46 throwaway instance; positive and negative constraint tests below |
| Apply `V2` to MySQL | Verified (8.0.46) | Flyway applied `V1` then `V2`; 12 domain tables. MySQL 8.4 LTS still untested. |
| Hibernate `ddl-auto=validate` against `V2` | Verified | Application context started with all five mapped entities; no schema mismatch. |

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
| Java 21 LTS | Java **26.0.2**; `JAVA_HOME` points at JDK 17 | Install JDK 21 and select it. Compilation with `--release 21` and the test suite both pass on JDK 26, but Spring Boot 3.3.x is not validated on it. |
| Maven 3.9+ | **Not installed system-wide** | Maven 3.9.9 was unpacked to `%TEMP%\mvn-portable` for this phase's verification. Install Maven properly or add a Maven Wrapper before relying on it. |
| MySQL 8.4 LTS | MySQL **8.0.46** | The schema applies cleanly to 8.0.46; the approved target is 8.4 and remains untested. |
| `dayflow_db` and app user | **Not created on the installed server** | `root` login fails, so credentials are unknown. Phase 1 was verified on a throwaway MySQL 8.0.46 instance on port 3307 instead. Create the real database and a dedicated user before Phase 2. |
| Node.js 20+ | Node **26.13.1** | Compatible. |
| npm 10+ | npm **11.20.0** | Compatible. |

## Verification performed in Phase 1

Environment: Maven 3.9.9 (portable), JDK 26.0.2 with `--release 21`, MySQL 8.0.46
on a throwaway data directory and port 3307. The installed MySQL service and its
unknown credentials were never touched.

```bash
mvn -B -DskipTests compile   # BUILD SUCCESS, 20 source files
mvn -B test                  # Tests run: 1, Failures: 0, Errors: 0
mvn -B -DskipTests spring-boot:run \
  -Dspring-boot.run.arguments=--spring.main.web-application-type=none
```

Results:

- Flyway applied `1 - initial schema` and `2 - workspace tenancy`; schema history
  reports `success = 1` for both.
- 12 domain tables plus `flyway_schema_history`.
- Hibernate `ddl-auto=validate` accepted every mapped entity; the context started
  in 5.0 s.
- `HealthControllerTest` passes: `GET /api/v1/health` returns the envelope.

Constraint tests against the migrated schema:

| # | Check | Expected | Result |
|---|---|---|---|
| A | Second `OWNER` in one workspace | Rejected | `ERROR 1062` on `uk_workspace_members_single_owner` |
| B | Task filed under another workspace's project | Rejected | `ERROR 1452` on `fk_tasks_project_workspace` |
| C | Task assigned to a non-member | Rejected | `ERROR 1452` on `fk_tasks_assignee_member` |
| D | Delete a category referenced by a task | Rejected | `ERROR 1451` on `fk_tasks_category_owner` |
| E | Remove a member with assigned tasks | Rejected | `ERROR 1451` on `fk_tasks_assignee_member` |
| F | Role outside `OWNER`/`ADMIN`/`MEMBER` | Rejected | `ERROR 3819` on `chk_workspace_members_role` |
| G | `status = COMPLETED` with `completed_at` NULL | Rejected | `ERROR 3819` on `chk_tasks_completed` |
| H | Backlog task (NULL project, NULL assignee) | Accepted | Inserted |

The throwaway instance was shut down and its data directory removed afterwards.

## Verification commands for a real environment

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

Expected results:

- `mvn test` passes `HealthControllerTest` and compiles every entity.
- Backend starts and Flyway applies `V1` then `V2`.
- Hibernate `validate` reports no schema mismatch against the mapped entities.
- `GET /api/v1/health` returns the success envelope.
- Frontend builds, its smoke test passes, and the shell reports the backend as
  connected.

## What was created in Phase 1

### Database

- `db/migration/V2__workspace_tenancy.sql`

### Backend persistence layer

- `user/User.java`, `user/UserRepository.java`
- `workspace/Workspace.java`, `workspace/WorkspaceMember.java`,
  `workspace/WorkspaceRole.java`, `workspace/WorkspaceRepository.java`,
  `workspace/WorkspaceMemberRepository.java`
- `project/Project.java`, `project/ProjectRepository.java`
- `task/Task.java`, `task/TaskStatus.java`, `task/TaskPriority.java`,
  `task/TaskType.java`, `task/TaskRepository.java`

### Documentation

- `docs/adr/0003-workspace-tenancy.md`
- `docs/DECISIONS.md` — D-021 … D-029
- `docs/DATABASE.md` — V2 tables, hybrid ownership rules, deletion rules, indexes
- `AGENTS.md` — module 5.9, workspace isolation rules, revised phase plan

## Known limitations

- Verification ran on JDK 26 with `--release 21` and on MySQL **8.0.46**, not on
  the approved JDK 21 / MySQL 8.4 LTS pairing. Behaviour on the approved versions
  is expected to match but has not been measured.
- Maven 3.9.9 is only unpacked in `%TEMP%`; it is not installed and there is no
  Maven Wrapper in the repository.
- The real `dayflow_db` on the installed MySQL service does not exist yet. Phase 1
  was verified against a throwaway instance.
- `workspaces` has no `owner_id`; ownership is the `OWNER` membership row
  (D-027). Services must create the workspace and its owner membership in one
  transaction.
- Deleting a user still cascades to authored tasks, including shared ones
  (D-029). Account deletion is deferred to Phase 3.
- Removing a workspace member is blocked while tasks are assigned to them, so the
  member-removal flow must reassign tasks first.
- `reminders` still assumes reminder owner == task author (D-026). Deferred.
- No service or controller code exists for workspaces, projects or tasks. The
  repositories are not yet exercised by application code.

## Next step

Phase 1 is implemented and verified on MySQL 8.0.46. Before Phase 2:

1. Install JDK 21 and Maven 3.9+ (or commit a Maven Wrapper), and confirm the
   build on the approved versions.
2. Create `dayflow_db` and a dedicated application user on the installed MySQL
   server, then set `SPRING_DATASOURCE_*` in `.env`.
3. Approve **Phase 2 — Backend foundation and authentication**.
