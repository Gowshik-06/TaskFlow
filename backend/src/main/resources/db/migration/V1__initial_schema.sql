-- ===========================================================================
-- DayFlow — initial schema
-- Migration: V1
--
-- Conventions
--   * Engine: InnoDB, charset utf8mb4, collation utf8mb4_0900_ai_ci.
--   * All instants are stored in UTC as DATETIME(6).
--   * User-owned rows carry user_id. Composite foreign keys on (id, user_id)
--     prevent cross-user references at the database level.
--   * Flyway owns the schema; Hibernate runs with ddl-auto=validate.
-- ===========================================================================

CREATE TABLE users (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255)    NOT NULL,
    password_hash VARCHAR(255)    NOT NULL,
    full_name     VARCHAR(150)    NOT NULL,
    created_at    DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                  ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE user_settings (
    id                    BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT,
    user_id               BIGINT UNSIGNED  NOT NULL,
    timezone              VARCHAR(64)      NOT NULL DEFAULT 'UTC',
    theme                 VARCHAR(10)      NOT NULL DEFAULT 'LIGHT',
    week_starts_on        TINYINT UNSIGNED NOT NULL DEFAULT 1,
    email_notifications   BOOLEAN          NOT NULL DEFAULT TRUE,
    push_notifications    BOOLEAN          NOT NULL DEFAULT TRUE,
    reminder_lead_minutes INT UNSIGNED     NOT NULL DEFAULT 15,
    created_at            DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                           ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_settings_user (user_id),
    CONSTRAINT fk_user_settings_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_user_settings_theme
        CHECK (theme IN ('LIGHT', 'DARK', 'SYSTEM')),
    CONSTRAINT chk_user_settings_week_start
        CHECK (week_starts_on BETWEEN 1 AND 7),
    CONSTRAINT chk_user_settings_lead
        CHECK (reminder_lead_minutes BETWEEN 0 AND 10080)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE refresh_tokens (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    token_hash CHAR(64)        NOT NULL,
    expires_at DATETIME(6)     NOT NULL,
    revoked    BOOLEAN         NOT NULL DEFAULT FALSE,
    revoked_at DATETIME(6)     NULL,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_tokens_hash (token_hash),
    KEY idx_refresh_tokens_user (user_id),
    KEY idx_refresh_tokens_expiry (expires_at),
    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE categories (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    name       VARCHAR(80)     NOT NULL,
    color      VARCHAR(7)      NULL,
    is_default BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                               ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_user_name (user_id, name),
    UNIQUE KEY uk_categories_id_user (id, user_id),
    CONSTRAINT fk_categories_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE subjects (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    name       VARCHAR(120)    NOT NULL,
    code       VARCHAR(40)     NULL,
    color      VARCHAR(7)      NULL,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                               ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_subjects_user_name (user_id, name),
    UNIQUE KEY uk_subjects_id_user (id, user_id),
    CONSTRAINT fk_subjects_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE tasks (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      BIGINT UNSIGNED NOT NULL,
    category_id  BIGINT UNSIGNED NULL,
    subject_id   BIGINT UNSIGNED NULL,
    title        VARCHAR(255)    NOT NULL,
    description  TEXT            NULL,
    priority     VARCHAR(10)     NOT NULL DEFAULT 'MEDIUM',
    status       VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    task_type    VARCHAR(30)     NOT NULL DEFAULT 'GENERAL',
    start_at     DATETIME(6)     NULL,
    due_at       DATETIME(6)     NULL,
    completed_at DATETIME(6)     NULL,
    created_at   DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                 ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_tasks_id_user (id, user_id),
    KEY idx_tasks_user_status_due (user_id, status, due_at),
    KEY idx_tasks_user_due (user_id, due_at),
    KEY idx_tasks_user_created (user_id, created_at),
    KEY idx_tasks_category_owner (category_id, user_id),
    KEY idx_tasks_subject_owner (subject_id, user_id),
    CONSTRAINT fk_tasks_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    -- Composite ownership keys make cross-user category/subject references
    -- impossible. Service code must reassign or clear tasks before deleting a
    -- category or subject so the cascade is never a surprise.
    CONSTRAINT fk_tasks_category_owner
        FOREIGN KEY (category_id, user_id)
        REFERENCES categories (id, user_id) ON DELETE CASCADE,
    CONSTRAINT fk_tasks_subject_owner
        FOREIGN KEY (subject_id, user_id)
        REFERENCES subjects (id, user_id) ON DELETE CASCADE,
    CONSTRAINT chk_tasks_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    CONSTRAINT chk_tasks_status
        CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT chk_tasks_type
        CHECK (task_type IN ('GENERAL', 'ASSIGNMENT', 'EXAMINATION',
                             'PROJECT', 'LAB_RECORD', 'SEMINAR')),
    CONSTRAINT chk_tasks_completed
        CHECK ((status = 'COMPLETED' AND completed_at IS NOT NULL)
            OR (status <> 'COMPLETED' AND completed_at IS NULL))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE task_schedules (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    task_id    BIGINT UNSIGNED NOT NULL,
    start_at   DATETIME(6)     NOT NULL,
    end_at     DATETIME(6)     NOT NULL,
    notes      VARCHAR(255)    NULL,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                               ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_task_schedules_user_start (user_id, start_at),
    KEY idx_task_schedules_task_owner (task_id, user_id),
    CONSTRAINT fk_task_schedules_task_owner
        FOREIGN KEY (task_id, user_id)
        REFERENCES tasks (id, user_id) ON DELETE CASCADE,
    CONSTRAINT chk_task_schedules_range
        CHECK (end_at > start_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE reminders (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    task_id    BIGINT UNSIGNED NOT NULL,
    remind_at  DATETIME(6)     NOT NULL,
    sent       BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_reminders_due (sent, remind_at),
    KEY idx_reminders_user (user_id),
    KEY idx_reminders_task_owner (task_id, user_id),
    CONSTRAINT fk_reminders_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_reminders_task_owner
        FOREIGN KEY (task_id, user_id)
        REFERENCES tasks (id, user_id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE notifications (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    task_id    BIGINT UNSIGNED NULL,
    type       VARCHAR(30)     NOT NULL,
    title      VARCHAR(200)    NOT NULL,
    message    VARCHAR(500)    NOT NULL,
    read_at    DATETIME(6)     NULL,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_notifications_user_created (user_id, created_at),
    KEY idx_notifications_user_read (user_id, read_at),
    KEY idx_notifications_task_owner (task_id, user_id),
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_task_owner
        FOREIGN KEY (task_id, user_id)
        REFERENCES tasks (id, user_id) ON DELETE CASCADE,
    CONSTRAINT chk_notifications_type
        CHECK (type IN ('TASK_REMINDER', 'DEADLINE_REMINDER', 'SYSTEM'))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
