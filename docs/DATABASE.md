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

The single central task table for personal and academic work. Academic tasks use
`subject_id` and `task_type` rather than a separate task system.

- `priority`: `LOW`, `MEDIUM`, `HIGH`
- `status`: `PENDING`, `IN_PROGRESS`, `COMPLETED`
- `task_type`: `GENERAL`, `ASSIGNMENT`, `EXAMINATION`, `PROJECT`,
  `LAB_RECORD`, `SEMINAR`
- `chk_tasks_completed` keeps `completed_at` consistent with `status`.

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

Every user-owned row carries `user_id`. Cross-user references are prevented with
composite foreign keys:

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

## Time rules

- Store instants in UTC as `DATETIME(6)`.
- Apply the user's IANA timezone only when calculating or displaying
  day/week boundaries.
- Do not store local times as if they were UTC.

## Deletion rules

- Deleting a user cascades to their settings, tokens, categories, subjects,
  tasks, schedules, reminders, and notifications.
- Deleting a task cascades to its schedules, reminders, and task-linked
  notifications.
- Service code must reassign or clear tasks before deleting a category or
  subject so the cascade is never a surprise.
- Avoid orphaned rows; rely on foreign keys, not application cleanup alone.

## Indexes

Indexes are defined in the migration for the known access paths:

- tasks by `(user_id, status, due_at)`, `(user_id, due_at)`, `(user_id, created_at)`
- schedules by `(user_id, start_at)`
- reminders by `(sent, remind_at)`
- notifications by `(user_id, created_at)` and `(user_id, read_at)`
- refresh tokens by `(user_id)` and `(expires_at)`

Review query plans before adding or removing indexes.
