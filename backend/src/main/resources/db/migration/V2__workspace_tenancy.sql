-- ===========================================================================
-- DayFlow — workspace tenancy
-- Migration: V2
-- Decision: ADR 0003 (D-021 … D-029)
--
-- Adds the collaboration scope on top of the single-owner model from V1:
--   * workspaces contain projects, projects contain tasks
--   * membership (not row ownership) authorizes workspace-scoped resources
--   * cross-workspace references are impossible at the database level
--
-- V1 is not edited. This migration is additive except for the two
-- category/subject foreign keys on tasks, which are re-declared so that
-- deleting a personal label can no longer cascade into shared tasks.
--
-- Deployment note: `tasks.workspace_id` is NOT NULL. V1 has never been
-- applied to any environment and the table is empty, so no backfill is
-- required. If V1 was ever applied elsewhere with rows present, this
-- migration fails loudly instead of guessing a workspace.
-- ===========================================================================

CREATE TABLE workspaces (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name       VARCHAR(120)    NOT NULL,
    slug       VARCHAR(80)     NOT NULL,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                               ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_workspaces_slug (slug)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- Ownership is a membership role, not a column on workspaces (D-027).
-- `owner_slot` is a generated column used only to enforce "at most one OWNER
-- per workspace": it is 1 for the OWNER row and NULL otherwise, and MySQL
-- allows many NULLs in a unique index but only one 1.
CREATE TABLE workspace_members (
    id            BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT,
    workspace_id  BIGINT UNSIGNED  NOT NULL,
    user_id       BIGINT UNSIGNED  NOT NULL,
    role          VARCHAR(10)      NOT NULL DEFAULT 'MEMBER',
    owner_slot    TINYINT UNSIGNED GENERATED ALWAYS AS
                  (CASE WHEN role = 'OWNER' THEN 1 ELSE NULL END) STORED,
    created_at    DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                   ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    -- One membership per user per workspace, and the FK target that binds task
    -- assignees to actual members.
    UNIQUE KEY uk_workspace_members_workspace_user (workspace_id, user_id),
    UNIQUE KEY uk_workspace_members_single_owner (workspace_id, owner_slot),
    -- "Which workspaces do I belong to?"
    KEY idx_workspace_members_user (user_id, workspace_id),
    CONSTRAINT fk_workspace_members_workspace
        FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_workspace_members_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_workspace_members_role
        CHECK (role IN ('OWNER', 'ADMIN', 'MEMBER'))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE projects (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    workspace_id BIGINT UNSIGNED NOT NULL,
    name         VARCHAR(120)    NOT NULL,
    description  VARCHAR(1000)   NULL,
    archived     BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at   DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                 ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_projects_workspace_name (workspace_id, name),
    -- Composite target for tasks (project_id, workspace_id).
    UNIQUE KEY uk_projects_id_workspace (id, workspace_id),
    KEY idx_projects_workspace_archived (workspace_id, archived),
    CONSTRAINT fk_projects_workspace
        FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- tasks gains its workspace scope. `user_id` keeps its name but now means
-- `created_by` (D-022): authorship only, never the authorization predicate.
-- ---------------------------------------------------------------------------
ALTER TABLE tasks
    ADD COLUMN workspace_id  BIGINT UNSIGNED  NOT NULL AFTER user_id,
    ADD COLUMN project_id    BIGINT UNSIGNED  NULL     AFTER workspace_id,
    ADD COLUMN assignee_id   BIGINT UNSIGNED  NULL     AFTER project_id,
    ADD COLUMN board_position INT UNSIGNED    NOT NULL DEFAULT 0
                              AFTER completed_at,
    ADD KEY idx_tasks_workspace_status_due (workspace_id, status, due_at),
    ADD KEY idx_tasks_project_board (project_id, status, board_position),
    ADD KEY idx_tasks_project_workspace (project_id, workspace_id),
    ADD KEY idx_tasks_workspace_assignee (workspace_id, assignee_id),
    ADD CONSTRAINT fk_tasks_workspace
        FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    -- A task cannot be filed under a project from another workspace.
    -- project_id NULL means "backlog", which MySQL does not check.
    ADD CONSTRAINT fk_tasks_project_workspace
        FOREIGN KEY (project_id, workspace_id)
        REFERENCES projects (id, workspace_id) ON DELETE CASCADE,
    -- A task cannot be assigned to a non-member. assignee_id NULL means
    -- "unassigned", which MySQL does not check.
    ADD CONSTRAINT fk_tasks_assignee_member
        FOREIGN KEY (workspace_id, assignee_id)
        REFERENCES workspace_members (workspace_id, user_id) ON DELETE RESTRICT;

-- ---------------------------------------------------------------------------
-- D-028: Personal labels must not destroy shared work (categories/subjects).
-- V1 declared these as ON DELETE CASCADE, which was harmless when a task had
-- exactly one owner. Under ADR 0003 a collaborator may attach their own
-- category to a task other people depend on, so a category delete would have
-- silently removed tasks from a whole workspace. RESTRICT makes the database
-- refuse, and the service layer reassigns or clears the label first.
-- ---------------------------------------------------------------------------
ALTER TABLE tasks DROP FOREIGN KEY fk_tasks_category_owner;
ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_category_owner
        FOREIGN KEY (category_id, user_id)
        REFERENCES categories (id, user_id) ON DELETE RESTRICT;

-- D-029: User deletion must not cascade to shared workspace tasks.
ALTER TABLE tasks DROP FOREIGN KEY fk_tasks_user;
ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT;

-- D-028 (continued): subject deletion restriction.
ALTER TABLE tasks DROP FOREIGN KEY fk_tasks_subject_owner;
ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_subject_owner
        FOREIGN KEY (subject_id, user_id)
        REFERENCES subjects (id, user_id) ON DELETE RESTRICT;
