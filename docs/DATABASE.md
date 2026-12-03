# Database Documentation

Database: **`dayflow_db`**
Engine: **InnoDB**
Charset / collation: **`utf8mb4` / `utf8mb4_0900_ai_ci`**
Schema owner: **Flyway** (`backend/src/main/resources/db/migration/`)
Hibernate mode: **`ddl-auto=validate`**

## Setup

Run once as a MySQL administrator:

```sql
CREATE DATABASE IF NOT EXISTS dayflow_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
```

The convenience script is `backend/scripts/create-database.sql`. Create a
dedicated application user and grant it privileges on `dayflow_db` only.

## Migration history

| Version | File | Description |
|---|---|---|
| V1 | `V1__initial_schema.sql` | Creates the initial DayFlow tables, constraints, and indexes. |
| V2 | `V2__workspace_tenancy.sql` | Adds `workspaces`, `workspace_members` and `projects`; scopes `tasks` to a workspace with project, assignee and board ordering; narrows label deletion to `RESTRICT`. |

Every future schema change must be a new `V{n}__{description}.sql` migration.
Never edit an applied migration.

## Tables

### `users`

Account identity. `email` is unique. `password_hash` stores a password hash, not
a password.

### `user_settings`

One row per user. Holds timezone (IANA name), theme, week-start preference,
notification preferences, and default reminder lead time.

### `refresh_tokens`

Hashed refresh tokens. `token_hash` is a 64-character SHA-256 hex digest.
`revoked`/`revoked_at` support logout and rotation.

### `categories`

User-owned task categories. `UNIQUE (user_id, name)` prevents duplicate names
per user. `UNIQUE (id, user_id)` enables composite ownership foreign keys.

### `subjects`

User-owned academic subjects. `UNIQUE (user_id, name)` and
`UNIQUE (id, user_id)` serve the same purposes as categories.

### `tasks`

The single central task table for personal, academic and collaborative work.
Academic tasks use `subject_id` and `task_type` rather than a separate task
system.

- `priority`: `LOW`, `MEDIUM`, `HIGH`
- `status`: `PENDING`, `IN_PROGRESS`, `COMPLETED`
- `task_type`: `GENERAL`, `ASSIGNMENT`, `EXAMINATION`, `PROJECT`,
  `LAB_RECORD`, `SEMINAR`
- `chk_tasks_completed` keeps `completed_at` consistent with `status`.

Workspace columns added by V2:

- `workspace_id` — required. The task's tenant. Deleting the workspace deletes
  the task.
- `project_id` — optional. `NULL` means the project backlog.
- `assignee_id` — optional. `NULL` means unassigned.
- `board_position` — non-negative ordering value within `(project_id, status)`.
  The three statuses are the three Kanban columns; there is no second status
  field.

`user_id` is **authorship (`created_by`), never an authorization predicate**
(D-022). Do not add `user_id = :currentUser` to a task lookup.

### `workspaces`

A collaboration container. Ownership is not a column: it is the membership row
whose role is `OWNER` (D-027), enforced as exactly one per workspace by the
generated `owner_slot` column and `uk_workspace_members_single_owner`.

### `workspace_members`

Membership is the authorization predicate for workspace-scoped resources.

- `role`: `OWNER`, `ADMIN`, `MEMBER`.
- `UNIQUE (workspace_id, user_id)` — one membership per user per workspace, and
  the foreign-key target that binds task assignees to real members.
- `owner_slot` is `GENERATED ALWAYS AS (CASE WHEN role = 'OWNER' THEN 1 END)`
  and is not mapped by JPA. It exists only to make "at most one OWNER" a
  database rule rather than a service convention.

### `projects`

A project inside a workspace. `UNIQUE (workspace_id, name)` prevents duplicate
names in one workspace. `UNIQUE (id, workspace_id)` is the composite target that
stops a task being filed under another workspace's project. `archived` supports
soft removal, so hard deletion should be the exception.

### `task_schedules`

Scheduled time blocks. A task may have multiple sessions. `end_at > start_at`
is enforced. Rows cascade when the task or user is deleted.

### `reminders`

Reminder instants for tasks. `sent` supports a polling reminder worker in
Phase 4.

### `notifications`

In-app notifications with read state (`read_at`). `type` is one of
`TASK_REMINDER`, `DEADLINE_REMINDER`, `SYSTEM`.

## Ownership rules

Two tenancy models coexist (ADR 0003). Which one applies depends on the table.

### User-scoped resources

`user_settings`, `refresh_tokens`, `categories`, `subjects`, `task_schedules`,
`reminders` and `notifications` carry `user_id`. Cross-user references are
prevented with composite foreign keys:

```sql
tasks (category_id, user_id) -> categories (id, user_id)
tasks (subject_id, user_id)  -> subjects (id, user_id)
task_schedules (task_id, user_id) -> tasks (id, user_id)
reminders (task_id, user_id)      -> tasks (id, user_id)
notifications (task_id, user_id)  -> tasks (id, user_id)
```

Because `category_id`, `subject_id`, and `notifications.task_id` are nullable,
MySQL does not enforce the composite key when the optional column is `NULL`.
Ownership is still enforced for every non-null reference.

Service code must query by both the resource ID and the authenticated user ID,
for example `findByIdAndUserId(taskId, currentUserId)`. The authenticated user
ID always comes from the Spring Security context.

### Workspace-scoped resources

`workspaces`, `workspace_members`, `projects` and `tasks` are authorized by
membership, not by row ownership:

```sql
tasks (workspace_id)              -> workspaces (id)
tasks (project_id, workspace_id)  -> projects (id, workspace_id)
tasks (workspace_id, assignee_id) -> workspace_members (workspace_id, user_id)
```

- A task cannot reference a project from another workspace.
- A task cannot be assigned to a non-member.
- `NULL` `project_id` means backlog and `NULL` `assignee_id` means unassigned;
  neither reference is checked, which is intended.
- Service code resolves the caller's membership first, then queries by
  `workspace_id`. It never trusts a workspace or role supplied by the client.
- A resource in a foreign workspace returns `404`, not `403`, so its existence
  is not leaked.

`workspace_members` and `projects` cascade from `workspaces`, so deleting a
workspace deletes its projects and tasks.

## Time rules

- Store instants in UTC as `DATETIME(6)`.
- Apply the user's IANA timezone only when calculating or displaying
  day/week boundaries.
- Do not store local times as if they were UTC.

## Deletion rules

- Deleting a user cascades to their settings, tokens, categories, subjects,
  authored tasks, schedules, reminders, and notifications. Authored tasks in
  shared workspaces are included; Phase 3 must make account deletion an explicit
  flow that reassigns or archives them first (D-029).
- Deleting a workspace cascades to its memberships, projects, and tasks.
- Deleting a task cascades to its schedules, reminders, and task-linked
  notifications.
- Deleting a category or subject is `RESTRICT`ed while tasks reference it.
  Service code must reassign or clear the label first (D-028). `ON DELETE SET
  NULL` is not possible because the composite key includes the `NOT NULL`
  `user_id`.
- Removing a workspace member is `RESTRICT`ed while tasks are assigned to them.
  Reassign those tasks first.
- Avoid orphaned rows; rely on foreign keys, not application cleanup alone.

## Indexes

Indexes are defined in the migration for the known access paths:

- tasks by author `(user_id, status, due_at)`, `(user_id, due_at)`, `(user_id, created_at)`
- tasks by workspace `(workspace_id, status, due_at)` and `(workspace_id, assignee_id)`
- board ordering by `(project_id, status, board_position)`
- membership by `(user_id, workspace_id)` and the unique `(workspace_id, user_id)`
- projects by `(workspace_id, archived)`
- schedules by `(user_id, start_at)`
- reminders by `(sent, remind_at)`
- notifications by `(user_id, created_at)` and `(user_id, read_at)`
- refresh tokens by `(user_id)` and `(expires_at)`

Review query plans before adding or removing indexes.
