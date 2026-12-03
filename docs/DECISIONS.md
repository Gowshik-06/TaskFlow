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
| D-009 | In-memory access token + HttpOnly refresh-token cookie | Accepted (Phase 1) | Keeps tokens out of `localStorage`/`sessionStorage` and reduces XSS token theft. |
| D-010 | Hashed refresh tokens in MySQL, rotated and revoked | Accepted (Phase 1) | A stolen database row cannot be replayed; rotation limits the lifetime of a leaked token. |
| D-011 | DTOs for all API requests and responses | Accepted | Prevents entity leakage and keeps the API contract stable. |
| D-012 | Standard `ApiResponse` success envelope | Accepted | Consistent client handling and predictable error/loading states. |
| D-013 | Composite ownership foreign keys `(id, user_id)` | Accepted | Enforces user isolation at the database level, not only in service code. |
| D-014 | Ownership-scoped repository queries | Accepted | Every read/write is constrained by the authenticated user ID from the security context. |
| D-015 | Phase-gated development | Accepted | Avoids building unapproved features and keeps the foundation verifiable. |
| D-016 | No H2 for tests | Accepted | H2 does not behave identically to MySQL; integration tests use MySQL or Testcontainers. |
| D-017 | Two-family type system: Inter for UI/body, Literata for page titles and wordmark | Accepted | The approved Inter carries dense interface text; a bookish serif gives the academic-planner identity without a third face. |
| D-018 | CSS custom properties drive both Tailwind themes | Accepted | One utility set serves light and dark, and contrast can be audited in one place. |
| D-019 | Phase 0 follows the OS color scheme; no theme toggle yet | Accepted (Phase 1) | A user-facing toggle belongs to the settings module and must persist a preference server-side. |
| D-020 | Clerk (hosted auth) considered and rejected | Rejected | It would replace Spring Security, drop `refresh_tokens` from the schema, and move user identity outside MySQL — three changes the approved architecture forbids. Spring Security + JWT stands. |

## Change process

1. Propose the change and its impact.
2. Get explicit approval.
3. Update this file and, for architectural changes, add an ADR.
4. Update `docs/API.md` and/or `docs/DATABASE.md` when contracts change.
