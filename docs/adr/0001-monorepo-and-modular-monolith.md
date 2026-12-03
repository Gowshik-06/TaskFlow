# ADR 0001 — Monorepo and modular monolith

- **Status:** Accepted
- **Date:** 2026-12-03
- **Deciders:** DayFlow project owner

## Context

DayFlow has a React frontend and a Spring Boot backend that share a contract,
documentation, and database migrations. The product is developed by a small team
(or a single developer) and is expected to grow feature by feature.

## Decision

Use a single Git repository containing two separate applications:

```text
frontend/   React + TypeScript + Vite
backend/    Spring Boot + Maven
docs/       Architecture, API, database, and progress documentation
```

The backend is a **modular monolith** with layered packages:

- `common` — shared API envelopes, configuration, and cross-cutting concerns
- `health` — operational endpoints
- feature packages added per approved phase (for example `auth`, `task`,
  `schedule`, `academic`, `notification`, `progress`)

Controllers delegate to services; services use repositories; entities never
cross the API boundary.

## Consequences

### Positive

- One clone, one review process, and one place for the API contract.
- Database migrations sit next to the backend that uses them.
- No distributed-system overhead while the product is small.
- Feature packages can be extracted later if scale ever requires it.

### Negative

- Frontend and backend toolchains must both be installed.
- CI must build and test two applications.
- Discipline is required to keep package boundaries clean.

## Alternatives considered

- **Separate repositories:** rejected because it fragments the contract and
  documentation for a small project.
- **Microservices:** rejected as unnecessary operational complexity.
- **Single full-stack framework:** rejected because the approved stack is
  explicitly React plus Spring Boot.
