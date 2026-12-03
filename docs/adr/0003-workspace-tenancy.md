# ADR 0003 — Workspace tenancy for projects and tasks

- **Status:** Accepted
- **Date:** 2026-12-03
- **Amends:** D-013, D-014 (narrowed to personal resources)
- **Related:** D-021, D-022, D-023, D-024, D-025

## Context

DayFlow was designed as a single-owner planner. Every user-owned row carries
`user_id`, and composite foreign keys on `(id, user_id)` make cross-user
references impossible at the database level. Authorization is column equality:
`WHERE user_id = :currentUser`.

The TaskFlow scope adds collaboration: workspaces that contain projects, which
contain tasks, with several users per workspace and different roles. That scope
cannot be authorized by column equality, because a collaborator legitimately
reads and writes rows they do not own.

Two tenancy models now coexist in one database. This ADR records which model
applies where, and why the boundary falls where it does.

## Decision

Adopt a **hybrid tenancy model**. Workspace tenancy is additive; it does not
replace user ownership.

| Resource | Scope | Authorization predicate |
|---|---|---|
| `user_settings`, `refresh_tokens` | user | `user_id = :currentUser` |
| `categories`, `subjects` | user | `user_id = :currentUser` |
| `task_schedules`, `reminders`, `notifications` | user | `user_id = :currentUser` |
| `workspaces` | workspace | membership row exists |
| `workspace_members` | workspace | membership row exists |
| `projects` | workspace | membership row exists |
| `tasks` | workspace | membership row exists |

`tasks` remains the single task table. It gains `workspace_id`, `project_id`,
`assignee_id`, and `board_position`.

`tasks.user_id` is retained but **redefined as `created_by`**: it records
authorship and is never used as the authorization predicate. Existing queries
must not be "fixed" by adding `user_id = :currentUser` to a task lookup; that
would silently break collaboration.

## Model

```text
users ──< workspace_members >── workspaces ──< projects ──< tasks
                    │                                          │
                    └──────────── assignee_id ─────────────────┘
```

A workspace has no `owner_id`. Ownership is the membership row whose role is
`OWNER`, so there is one authority source rather than two. The database enforces
at most one OWNER per workspace with a stored generated column and a unique
index (D-027).

Enforcement layers, strongest first:

1. **Composite foreign keys.** `tasks (project_id, workspace_id)` references
   `projects (id, workspace_id)`, so a task cannot be filed under a project from
   another workspace. `tasks (workspace_id, assignee_id)` references
   `workspace_members (workspace_id, user_id)`, so a task cannot be assigned to a
   non-member.
2. **Membership resolution in the service layer.** Every workspace-scoped request
   resolves the caller's membership and role once, then queries by
   `workspace_id`. A resource from a foreign workspace must return `404`, not
   `403`, so existence is not leaked.
3. **Role checks.** Mutations additionally require an authorized role; see D-023.

A failed membership resolution and a nonexistent resource are indistinguishable
to the caller by design.

## Consequences

**Positive**

- Collaboration is possible without weakening the personal-resource model.
- Cross-workspace references remain impossible at the database level, not only
  in code.
- `tasks` stays a single table, so the academic planner features keep working.

**Negative / accepted costs**

- Two authorization predicates now exist. Every repository must be explicit
  about which one applies; a default that guesses is a vulnerability.
- `tasks.user_id` changes meaning. Any future code that treats it as ownership is
  a bug. This is the highest-risk part of the change.
- The composite ownership FKs `(category_id, user_id)` and `(subject_id, user_id)`
  on `tasks` still bind category and subject to the **author**, not the
  workspace. A collaborator editing a task cannot attach their own category. This
  is accepted for now; categories remain personal labels (D-024). Because those
  labels now belong to one person but are referenced by shared work, their
  delete behaviour is `RESTRICT` rather than `CASCADE` (D-028).
- Deleting a user cascades to the tasks they authored, including tasks other
  people depend on. Phase 3 must implement account deletion as an explicit
  reassign-or-archive flow (D-029).
- `reminders (task_id, user_id)` assumes reminder owner == task owner. That is
  wrong once a task can be assigned to someone else. Resolved in the reminders
  phase, not here (D-026).

## Alternatives considered

**Replace `user_id` with `workspace_id` everywhere.** Rejected: it forces a
personal workspace for every user before they can have a task, and rewrites
eight existing tables for no product benefit.

**Keep `user_id` and add a `workspace_id` that is advisory only.** Rejected: it
makes tenant isolation a convention rather than a constraint, which is exactly
the failure mode the security review identified.

**Add a separate `project_tasks` table for collaborative work.** Rejected: it
duplicates the task model and violates the rule that academic work must not fork
into a second task subsystem.
