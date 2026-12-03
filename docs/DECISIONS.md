# Technical Decisions

This file records decisions that affect the architecture or implementation.
Architecture-level decisions also get an ADR in [`adr/`](adr/).

| # | Decision | Status | Rationale |
|---|---|---|---|
| D-001 | Monorepo with separate `frontend/` and `backend/` applications | Accepted | One repository keeps the contract, docs, and migrations together while preserving application boundaries. |
| D-002 | Modular monolith, no microservices | Accepted | The product is small enough for one deployable backend; microservices would add operational cost without benefit. |
| D-003 | Spring Boot **3.3.5** on **Java 21** | Accepted | Stable release line with long-term support for Java 21. Exact version is pinned in `backend/pom.xml`. |
| D-004 | React **18.3.1**, Vite **5.4**, TypeScript **5.6** | Accepted | Mature, widely supported versions with a stable ecosystem for the approved libraries. |
| D-005 | Tailwind CSS with a token-based theme | Accepted | Keeps spacing, color, and typography consistent and makes the design system explicit. |
| D-006 | MySQL **8.4 LTS**, InnoDB, `utf8mb4` | Accepted | Relational integrity, strong FK support, and the approved database target. |
| D-007 | Flyway owns the schema; `ddl-auto=validate` | Accepted | Migrations are the single source of truth and are reviewable. Hibernate only checks entity/schema alignment. |
| D-008 | Store instants as UTC `DATETIME(6)` | Accepted | Avoids session-timezone drift; the user's IANA timezone is applied at the application boundary. |
| D-009 | In-memory access token + HttpOnly refresh-token cookie | Accepted (Phase 2) | Keeps tokens out of `localStorage`/`sessionStorage` and reduces XSS token theft. |
| D-010 | Hashed refresh tokens in MySQL, rotated and revoked | Accepted (Phase 2) | A stolen database row cannot be replayed; rotation limits the lifetime of a leaked token. |
| D-011 | DTOs for all API requests and responses | Accepted | Prevents entity leakage and keeps the API contract stable. |
| D-012 | Standard `ApiResponse` success envelope | Accepted | Consistent client handling and predictable error/loading states. |
| D-013 | Composite ownership foreign keys `(id, user_id)` | Accepted | Enforces user isolation at the database level, not only in service code. |
| D-014 | Ownership-scoped repository queries | Accepted | Every read/write is constrained by the authenticated user ID from the security context. |
| D-015 | Phase-gated development | Accepted | Avoids building unapproved features and keeps the foundation verifiable. |
| D-016 | No H2 for tests | Accepted | H2 does not behave identically to MySQL; integration tests use MySQL or Testcontainers. |
| D-017 | Two-family type system: Inter for UI/body, Literata for page titles and wordmark | Accepted | The approved Inter carries dense interface text; a bookish serif gives the academic-planner identity without a third face. |
| D-018 | CSS custom properties drive both Tailwind themes | Accepted | One utility set serves light and dark, and contrast can be audited in one place. |
| D-019 | Phase 0 follows the OS color scheme; no theme toggle yet | Accepted (deferred) | A user-facing toggle belongs to the settings module and must persist a preference server-side. |
| D-020 | Clerk (hosted auth) considered and rejected | Rejected | It would replace Spring Security, drop `refresh_tokens` from the schema, and move user identity outside MySQL — three changes the approved architecture forbids. Spring Security + JWT stands. |
| D-021 | Hybrid tenancy: workspace-scoped projects and tasks, user-scoped personal resources | Accepted | Collaboration requires membership authorization; personal resources do not, and rewriting them would gain nothing. See ADR 0003. |
| D-022 | `tasks.user_id` redefined as `created_by`, never an authorization predicate | Accepted | Tasks are workspace-scoped. Using the author column for access control would break collaboration and invite IDOR. |
| D-023 | Workspace roles `OWNER`, `ADMIN`, `MEMBER` | Accepted | OWNER transfers/deletes the workspace; ADMIN manages members and projects; MEMBER creates, edits, and moves tasks. |
| D-024 | Categories remain personal labels; projects are the collaborative container | Accepted | Two grouping axes by design. Folding categories into projects would be a larger migration with no clear product gain. |
| D-025 | D-013/D-014 narrowed to personal resources | Accepted | Composite `(id, user_id)` FKs and ownership-scoped queries still apply to user-owned rows; workspace rows use membership predicates instead. |
| D-026 | `reminders` ownership semantics deferred to the reminders phase | Deferred | `reminders (task_id, user_id)` assumes reminder owner == task owner, which shared tasks break. Resolved by a later migration, not by V2. |
| D-027 | Workspace ownership is a membership role, not a `workspaces.owner_id` column | Accepted | A duplicated authority field invites divergence. `workspace_members` is the single source; a stored generated column plus a unique index enforce at most one OWNER per workspace. |
| D-028 | Category and subject deletion is `RESTRICT`, not `CASCADE` | Accepted | Once tasks are shared, one member deleting a personal label could delete another member's tasks. The service layer must reassign or clear the label first. |
| D-029 | Deleting a user still cascades to the tasks they authored, including shared ones | Accepted, risk noted | `tasks.user_id` is `NOT NULL` and part of `uk_tasks_id_user`, so the author of a task cannot be nulled without breaking the child composite keys. Phase 3 must implement account deletion as an explicit flow that reassigns or archives authored tasks before deleting the user. |

## Change process

1. Propose the change and its impact.
2. Get explicit approval.
3. Update this file and, for architectural changes, add an ADR.
4. Update `docs/API.md` and/or `docs/DATABASE.md` when contracts change.
